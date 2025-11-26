package com.ais.tracker;

import com.ais.tracker.config.JobConfiguration;
import com.ais.tracker.model.DarkPeriodEvent;
import com.ais.tracker.model.PositionReport;
import com.ais.tracker.operator.GapDetectorOperator;
import com.ais.tracker.serialization.DarkPeriodEventSerializationSchema;
import com.ais.tracker.source.EnhancedMockAISSource;
import com.ais.tracker.source.EnhancedMockAISSourceConfig;
import com.ais.tracker.source.RealAISSource;
import org.apache.flink.connector.jdbc.JdbcConnectionOptions;
import org.apache.flink.connector.jdbc.JdbcExecutionOptions;
import org.apache.flink.connector.jdbc.JdbcSink;
import org.apache.flink.connector.jdbc.JdbcStatementBuilder;
import org.apache.flink.connector.kafka.sink.KafkaRecordSerializationSchema;
import org.apache.flink.connector.kafka.sink.KafkaSink;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.streaming.api.functions.sink.SinkFunction;
import org.apache.flink.streaming.api.functions.source.SourceFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;

/**
 * Main entry point for the AIS Dark Vessel Tracker Flink job.
 * This job processes AIS position reports to detect dark periods and score them for risk.
 */
public class AISTrackerJob {
    
    private static final Logger LOG = LoggerFactory.getLogger(AISTrackerJob.class);
    
    public static void main(String[] args) {
        try {
            // Parse configuration
            JobConfiguration config = parseConfiguration(args);
            LOG.info("Starting AIS Tracker Job with configuration: {}", config);
            
            // Create execution environment
            StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
            
            // Enable checkpointing for fault tolerance
            env.enableCheckpointing(60000); // Checkpoint every 60 seconds
            
            // Build and execute pipeline
            buildPipeline(env, config);
            
            // Execute job
            LOG.info("Submitting AIS Tracker Job to Flink");
            env.execute("AIS Dark Vessel Tracker");
            
        } catch (Exception e) {
            LOG.error("Fatal error in AIS Tracker job", e);
            System.exit(1);
        }
    }
    
    /**
     * Parses configuration from command-line arguments or environment variables.
     */
    private static JobConfiguration parseConfiguration(String[] args) {
        JobConfiguration config;
        
        if (args.length > 0) {
            LOG.info("Parsing configuration from command-line arguments");
            config = JobConfiguration.fromArgs(args);
        } else {
            LOG.info("No command-line arguments provided, checking environment variables");
            config = JobConfiguration.fromEnvironment();
        }
        
        return config;
    }
    
    /**
     * Creates the appropriate data source based on configuration.
     */
    private static SourceFunction<PositionReport> createSource(JobConfiguration config) {
        String sourceType = config.getSourceType().toLowerCase();
        
        if ("real".equals(sourceType)) {
            LOG.info("Creating Real AIS Source with API: {}, bbox: {}, polling interval: {}s",
                    config.getApiUrl(), config.getBoundingBox(), config.getPollingIntervalSeconds());
            
            return new RealAISSource(
                config.getApiUrl(),
                config.getApiUsername(),
                config.getApiPassword(),
                config.getBoundingBox(),
                config.getPollingIntervalSeconds()
            );
        } else {
            LOG.info("Creating Enhanced Mock AIS Source with 100 Pacific and 100 Africa vessels");
            EnhancedMockAISSourceConfig mockConfig = new EnhancedMockAISSourceConfig();
            mockConfig.validate();
            return new EnhancedMockAISSource(mockConfig);
        }
    }
    
    /**
     * Builds the complete data pipeline from source to sink.
     */
    private static void buildPipeline(StreamExecutionEnvironment env, JobConfiguration config) {
        // 1. Create position reports stream from source
        DataStream<PositionReport> positions = env
            .addSource(createSource(config))
            .name("AIS Position Source")
            .uid("ais-position-source")
            .assignTimestampsAndWatermarks(
                org.apache.flink.api.common.eventtime.WatermarkStrategy
                    .<PositionReport>forBoundedOutOfOrderness(
                        java.time.Duration.ofSeconds(30))
                    .withTimestampAssigner((report, timestamp) -> report.getTimestamp())
            );
        
        LOG.info("Created position reports stream with watermark strategy");
        
        // 2. Write position reports directly to TimescaleDB via JDBC
        SinkFunction<PositionReport> timescaleSink = createTimescaleDBSink();
        
        positions
            .addSink(timescaleSink)
            .name("TimescaleDB Position Sink")
            .uid("timescaledb-position-sink");
        
        LOG.info("Created TimescaleDB sink for vessel positions");
        
        // 3. Detect dark periods by keying on MMSI and processing gaps
        DataStream<DarkPeriodEvent> darkPeriodEvents = positions
            .keyBy(PositionReport::getMmsi)
            .process(new GapDetectorOperator())
            .name("Gap Detector")
            .uid("gap-detector");
        
        LOG.info("Added gap detection operator");
        
        // Configure Kafka producer properties for dark period events
        java.util.Properties producerProps = new java.util.Properties();
        producerProps.setProperty("linger.ms", "50");
        producerProps.setProperty("batch.size", "16384");
        producerProps.setProperty("buffer.memory", "33554432");
        producerProps.setProperty("compression.type", "snappy");
        producerProps.setProperty("request.timeout.ms", "30000");
        producerProps.setProperty("delivery.timeout.ms", "120000");
        producerProps.setProperty("acks", "1");
        
        // 4. Create Kafka sink for dark period events
        KafkaSink<DarkPeriodEvent> darkPeriodSink = KafkaSink.<DarkPeriodEvent>builder()
            .setBootstrapServers(config.getKafkaBootstrapServers())
            .setRecordSerializer(
                KafkaRecordSerializationSchema.builder()
                    .setTopic(config.getKafkaTopic())
                    .setValueSerializationSchema(new DarkPeriodEventSerializationSchema())
                    .build()
            )
            .setKafkaProducerConfig(producerProps)
            .build();
        
        LOG.info("Created Kafka sink for topic: {} at servers: {}", 
                config.getKafkaTopic(), config.getKafkaBootstrapServers());
        
        // 5. Connect dark period events to Kafka sink
        darkPeriodEvents
            .sinkTo(darkPeriodSink)
            .name("Dark Period Sink")
            .uid("dark-period-sink");
        
        LOG.info("Pipeline construction complete");
    }
    
    /**
     * Creates a JDBC sink for writing position reports to TimescaleDB.
     * Uses upsert logic to handle duplicate records.
     */
    private static SinkFunction<PositionReport> createTimescaleDBSink() {
        // Get database connection details from environment or use defaults
        String jdbcUrl = System.getenv().getOrDefault("JDBC_URL", 
            "jdbc:postgresql://postgres:5432/ais_tracker");
        String username = System.getenv().getOrDefault("JDBC_USERNAME", "postgres");
        String password = System.getenv().getOrDefault("JDBC_PASSWORD", "postgres");
        
        LOG.info("Creating TimescaleDB JDBC sink with URL: {}", jdbcUrl);
        
        // Upsert SQL statement with ON CONFLICT clause
        String upsertSQL = 
            "INSERT INTO vessel_positions " +
            "(time, mmsi, latitude, longitude, speed_over_ground, course_over_ground, " +
            "vessel_name, ship_type, valid) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON CONFLICT (mmsi, time) DO UPDATE SET " +
            "latitude = EXCLUDED.latitude, " +
            "longitude = EXCLUDED.longitude, " +
            "speed_over_ground = EXCLUDED.speed_over_ground, " +
            "course_over_ground = EXCLUDED.course_over_ground, " +
            "vessel_name = EXCLUDED.vessel_name, " +
            "ship_type = EXCLUDED.ship_type, " +
            "valid = EXCLUDED.valid";
        
        // Configure JDBC connection options
        JdbcConnectionOptions connectionOptions = new JdbcConnectionOptions.JdbcConnectionOptionsBuilder()
            .withUrl(jdbcUrl)
            .withDriverName("org.postgresql.Driver")
            .withUsername(username)
            .withPassword(password)
            .build();
        
        // Configure execution options for batching and retries
        JdbcExecutionOptions executionOptions = JdbcExecutionOptions.builder()
            .withBatchSize(1000)                    // Batch 1000 records
            .withBatchIntervalMs(200)               // Or flush every 200ms
            .withMaxRetries(3)                      // Retry up to 3 times on failure
            .build();
        
        // Create statement builder to map PositionReport to SQL parameters
        JdbcStatementBuilder<PositionReport> statementBuilder = (ps, report) -> {
            ps.setTimestamp(1, new Timestamp(report.getTimestamp()));
            ps.setString(2, report.getMmsi());
            ps.setDouble(3, report.getLatitude());
            ps.setDouble(4, report.getLongitude());
            ps.setDouble(5, report.getSpeedOverGround());
            ps.setDouble(6, report.getCourseOverGround());
            ps.setString(7, report.getVesselName());
            ps.setInt(8, report.getShipType());
            ps.setBoolean(9, report.isValid());
        };
        
        return JdbcSink.sink(
            upsertSQL,
            statementBuilder,
            executionOptions,
            connectionOptions
        );
    }
}
