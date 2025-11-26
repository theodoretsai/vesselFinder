package com.ais.tracker.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Configuration class for the AIS Tracker Flink job.
 * Supports configuration via command-line arguments and environment variables.
 */
public class JobConfiguration {
    
    private static final Logger LOG = LoggerFactory.getLogger(JobConfiguration.class);
    
    private String sourceType;
    private String apiUrl;
    private String apiUsername;
    private String apiPassword;
    private String boundingBox;
    private int pollingIntervalSeconds;
    private String kafkaBootstrapServers;
    private String kafkaTopic;
    
    // Default constructor
    public JobConfiguration() {
    }
    
    /**
     * Creates configuration with default values.
     */
    public static JobConfiguration getDefaults() {
        JobConfiguration config = new JobConfiguration();
        config.sourceType = "mock";
        config.apiUrl = "https://kystdatahuset.no/ws/api";
        config.apiUsername = "";
        config.apiPassword = "";
        config.boundingBox = "4,58,31,71"; // Norway coast
        config.pollingIntervalSeconds = 30;
        config.kafkaBootstrapServers = "kafka:9093";
        config.kafkaTopic = "dark-period-events";
        return config;
    }
    
    /**
     * Parses configuration from command-line arguments.
     * Supported arguments:
     *   --source-type <mock|real>
     *   --api-url <url>
     *   --bounding-box <minLon,minLat,maxLon,maxLat>
     *   --polling-interval <seconds>
     *   --kafka-bootstrap-servers <servers>
     *   --kafka-topic <topic>
     */
    public static JobConfiguration fromArgs(String[] args) {
        JobConfiguration config = getDefaults();
        
        for (int i = 0; i < args.length; i++) {
            if (i + 1 < args.length) {
                String arg = args[i];
                String value = args[i + 1];
                
                switch (arg) {
                    case "--source-type":
                        config.sourceType = value;
                        i++;
                        break;
                    case "--api-url":
                        config.apiUrl = value;
                        i++;
                        break;
                    case "--api-username":
                        config.apiUsername = value;
                        i++;
                        break;
                    case "--api-password":
                        config.apiPassword = value;
                        i++;
                        break;
                    case "--bounding-box":
                        config.boundingBox = value;
                        i++;
                        break;
                    case "--polling-interval":
                        try {
                            config.pollingIntervalSeconds = Integer.parseInt(value);
                            i++;
                        } catch (NumberFormatException e) {
                            LOG.warn("Invalid polling interval: {}, using default", value);
                        }
                        break;
                    case "--kafka-bootstrap-servers":
                        config.kafkaBootstrapServers = value;
                        i++;
                        break;
                    case "--kafka-topic":
                        config.kafkaTopic = value;
                        i++;
                        break;
                    default:
                        LOG.warn("Unknown argument: {}", arg);
                }
            }
        }
        
        config.validate();
        return config;
    }
    
    /**
     * Parses configuration from environment variables.
     * Supported variables:
     *   AIS_SOURCE_TYPE
     *   AIS_API_URL
     *   AIS_BOUNDING_BOX
     *   AIS_POLLING_INTERVAL
     *   KAFKA_BOOTSTRAP_SERVERS
     *   KAFKA_TOPIC
     */
    public static JobConfiguration fromEnvironment() {
        JobConfiguration config = getDefaults();
        
        String sourceType = System.getenv("AIS_SOURCE_TYPE");
        if (sourceType != null) {
            config.sourceType = sourceType;
        }
        
        String apiUrl = System.getenv("AIS_API_URL");
        if (apiUrl != null) {
            config.apiUrl = apiUrl;
        }
        
        String apiUsername = System.getenv("AIS_API_USERNAME");
        if (apiUsername != null) {
            config.apiUsername = apiUsername;
        }
        
        String apiPassword = System.getenv("AIS_API_PASSWORD");
        if (apiPassword != null) {
            config.apiPassword = apiPassword;
        }
        
        String boundingBox = System.getenv("AIS_BOUNDING_BOX");
        if (boundingBox != null) {
            config.boundingBox = boundingBox;
        }
        
        String pollingInterval = System.getenv("AIS_POLLING_INTERVAL");
        if (pollingInterval != null) {
            try {
                config.pollingIntervalSeconds = Integer.parseInt(pollingInterval);
            } catch (NumberFormatException e) {
                LOG.warn("Invalid AIS_POLLING_INTERVAL: {}, using default", pollingInterval);
            }
        }
        
        String kafkaServers = System.getenv("KAFKA_BOOTSTRAP_SERVERS");
        if (kafkaServers != null) {
            config.kafkaBootstrapServers = kafkaServers;
        }
        
        String kafkaTopic = System.getenv("KAFKA_TOPIC");
        if (kafkaTopic != null) {
            config.kafkaTopic = kafkaTopic;
        }
        
        config.validate();
        return config;
    }
    
    /**
     * Validates the configuration.
     */
    private void validate() {
        if (sourceType == null || sourceType.trim().isEmpty()) {
            throw new IllegalArgumentException("Source type cannot be null or empty");
        }
        
        if (!sourceType.equalsIgnoreCase("mock") && !sourceType.equalsIgnoreCase("real")) {
            throw new IllegalArgumentException("Source type must be 'mock' or 'real', got: " + sourceType);
        }
        
        if (pollingIntervalSeconds <= 0) {
            throw new IllegalArgumentException("Polling interval must be positive, got: " + pollingIntervalSeconds);
        }
        
        if (kafkaBootstrapServers == null || kafkaBootstrapServers.trim().isEmpty()) {
            throw new IllegalArgumentException("Kafka bootstrap servers cannot be null or empty");
        }
        
        if (kafkaTopic == null || kafkaTopic.trim().isEmpty()) {
            throw new IllegalArgumentException("Kafka topic cannot be null or empty");
        }
    }
    
    // Getters and setters
    public String getSourceType() {
        return sourceType;
    }
    
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
    
    public String getApiUrl() {
        return apiUrl;
    }
    
    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }
    
    public String getApiUsername() {
        return apiUsername;
    }
    
    public void setApiUsername(String apiUsername) {
        this.apiUsername = apiUsername;
    }
    
    public String getApiPassword() {
        return apiPassword;
    }
    
    public void setApiPassword(String apiPassword) {
        this.apiPassword = apiPassword;
    }
    
    public String getBoundingBox() {
        return boundingBox;
    }
    
    public void setBoundingBox(String boundingBox) {
        this.boundingBox = boundingBox;
    }
    
    public int getPollingIntervalSeconds() {
        return pollingIntervalSeconds;
    }
    
    public void setPollingIntervalSeconds(int pollingIntervalSeconds) {
        this.pollingIntervalSeconds = pollingIntervalSeconds;
    }
    
    public String getKafkaBootstrapServers() {
        return kafkaBootstrapServers;
    }
    
    public void setKafkaBootstrapServers(String kafkaBootstrapServers) {
        this.kafkaBootstrapServers = kafkaBootstrapServers;
    }
    
    public String getKafkaTopic() {
        return kafkaTopic;
    }
    
    public void setKafkaTopic(String kafkaTopic) {
        this.kafkaTopic = kafkaTopic;
    }
    
    @Override
    public String toString() {
        return "JobConfiguration{" +
               "sourceType='" + sourceType + '\'' +
               ", apiUrl='" + apiUrl + '\'' +
               ", boundingBox='" + boundingBox + '\'' +
               ", pollingIntervalSeconds=" + pollingIntervalSeconds +
               ", kafkaBootstrapServers='" + kafkaBootstrapServers + '\'' +
               ", kafkaTopic='" + kafkaTopic + '\'' +
               '}';
    }
}
