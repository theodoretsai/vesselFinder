# AIS Dark Vessel Tracker - Flink Pipeline

This Flink streaming job processes AIS (Automatic Identification System) position reports to detect dark periods when vessels stop transmitting their location.

## Overview

The pipeline consists of:

1. **Data Source**: Ingests AIS position reports from either:
   - **Mock Source**: Simulates 100 vessels with realistic movements and intentional dark periods
   - **Real Source**: Fetches live data from the Norwegian Coastal Administration API

2. **Gap Detector**: Monitors each vessel's transmission pattern and detects when they go dark (stop transmitting for 3x the expected interval)

3. **Kafka Sink**: Publishes detected dark period events to Kafka for downstream processing

## Architecture

```
┌─────────────────┐
│  AIS Source     │  (Mock or Real)
│  - Position     │
│    Reports      │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Gap Detector   │  (Keyed by MMSI)
│  - Tracks last  │
│    position     │
│  - Detects gaps │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Kafka Sink     │
│  - Dark Period  │
│    Events       │
└─────────────────┘
```

## Building

```bash
# Build the project
mvn clean package

# This creates: target/flink-pipeline-1.0-SNAPSHOT.jar
```

## Configuration

The job can be configured via command-line arguments or environment variables.

### Command-Line Arguments

```bash
--source-type <mock|real>              # Data source type (default: mock)
--api-url <url>                        # Norwegian API endpoint
--bounding-box <minLon,minLat,maxLon,maxLat>  # Geographic bounds
--polling-interval <seconds>           # API polling interval (default: 30)
--kafka-bootstrap-servers <servers>    # Kafka connection (default: localhost:9092)
--kafka-topic <topic>                  # Output topic (default: dark-period-events)
```

### Environment Variables

```bash
export AIS_SOURCE_TYPE=real
export AIS_API_URL=https://kystdatahuset.no/ws/api/ais/positions
export AIS_BOUNDING_BOX="4,58,31,71"
export AIS_POLLING_INTERVAL=30
export KAFKA_BOOTSTRAP_SERVERS=localhost:9092
export KAFKA_TOPIC=dark-period-events
```

## Running the Job

### Build

```bash
# Build the job
./scripts/build-flink-job.sh

# This creates: flink-pipeline/target/flink-pipeline-1.0-SNAPSHOT.jar
```

### Submit to Flink

```bash
# Submit with mock data (for testing)
./scripts/submit-flink-job.sh mock

# Submit with real data
./scripts/submit-flink-job.sh real

# Submit with custom configuration
./scripts/submit-flink-job.sh real --polling-interval 60 --bounding-box "4,58,31,71"

# List running jobs
./scripts/list-flink-jobs.sh

# Cancel a job (requires job ID from list-flink-jobs.sh)
./scripts/cancel-flink-job.sh <job-id>
```

### Monitor Job

```bash
# View Flink dashboard
open http://localhost:8081

# Monitor dark period events in Kafka
./scripts/monitor-dark-periods.sh
```

## Monitoring

### View Dark Period Events

```bash
# Monitor Kafka topic for dark period events
./scripts/monitor-dark-periods.sh

# Or directly with docker
docker exec -it ais-kafka kafka-console-consumer \
    --bootstrap-server localhost:9092 \
    --topic dark-period-events \
    --from-beginning
```

### Check Job Logs

When running locally, logs are printed to stdout. Look for:

- `Starting AIS Tracker Job with configuration: ...` - Job startup
- `Creating Mock/Real AIS Source...` - Source initialization
- `Created position reports stream` - Pipeline construction
- `Vessel X went dark...` - Dark period detection
- `Vessel X reappeared...` - Vessel reappearance

## Data Models

### PositionReport

Input data model representing an AIS position report:

```json
{
  "mmsi": "257012340",
  "latitude": 59.9139,
  "longitude": 10.7522,
  "speedOverGround": 12.3,
  "courseOverGround": 245.0,
  "timestamp": 1700000000000,
  "vesselName": "VESSEL_NAME",
  "shipType": 30
}
```

### DarkPeriodEvent

Output data model representing a dark period event:

```json
{
  "darkPeriodId": "uuid",
  "mmsi": "257012340",
  "type": "START",
  "timestamp": 1700000000000,
  "latitude": 59.9139,
  "longitude": 10.7522,
  "lastKnownPosition": { ... }
}
```

Event types:
- `START`: Vessel went dark (stopped transmitting)
- `END`: Vessel reappeared (resumed transmitting)

## Mock Data Source

The mock source simulates 100 vessels with:

- Diverse ship types (fishing, cargo, tanker, passenger, sailing, pleasure)
- Realistic speeds based on ship type
- Random movements within Norway coast bounds (58°N-71°N, 4°E-31°E)
- Intentional dark periods (10% probability per hour)
- Dark period duration: 30 minutes to 4 hours

## Real Data Source

The real source fetches data from the Norwegian Coastal Administration API:

- **API**: https://kystdatahuset.no/ws/api/ais/positions
- **Coverage**: Norwegian coastal waters
- **Update Frequency**: Configurable (default 30 seconds)
- **Fault Tolerance**: 
  - Exponential backoff retry (1s, 2s, 4s, 8s, 60s)
  - Circuit breaker (opens after 5 failures, 5-minute timeout)

## Gap Detection

The Gap Detector monitors each vessel independently (keyed by MMSI) and:

1. Tracks the last known position
2. Calculates expected next report time based on vessel speed:
   - High speed (>23 knots): 10 seconds
   - Normal speed (3-23 knots): 10 seconds
   - Low speed (<3 knots): 3 minutes
3. Sets a timer for 3x the expected interval
4. Emits a START event if timer fires without new report
5. Emits an END event when vessel reappears

## Troubleshooting

### Job won't start

- Check that Kafka is running: `docker ps | grep kafka`
- Verify JAR exists: `ls -lh flink-pipeline/target/*.jar`
- Check Java version: `java --version` (requires Java 21+)

### No dark periods detected

- With mock data: Wait 5-10 minutes for vessels to go dark
- With real data: Check API connectivity and response
- Verify Kafka topic: `./scripts/monitor-dark-periods.sh`

### API connection failures

- Check internet connectivity
- Verify API URL is correct
- Check API rate limits
- Review circuit breaker logs

### Kafka connection issues

- Verify Kafka is running: `docker ps | grep kafka`
- Check bootstrap servers configuration
- Ensure topic exists or can be auto-created

## Development

### Project Structure

```
flink-pipeline/
├── src/main/java/com/ais/tracker/
│   ├── AISTrackerJob.java           # Main entry point
│   ├── config/
│   │   └── JobConfiguration.java    # Configuration management
│   ├── model/
│   │   ├── PositionReport.java      # Input data model
│   │   └── DarkPeriodEvent.java     # Output data model
│   ├── operator/
│   │   └── GapDetectorOperator.java # Dark period detection
│   ├── serialization/
│   │   └── DarkPeriodEventSerializationSchema.java
│   └── source/
│       ├── MockAISSource.java       # Mock data generator
│       ├── RealAISSource.java       # Real API client
│       └── NorwegianAISClient.java  # API integration
└── pom.xml
```

### Adding New Features

1. **New Data Sources**: Implement `SourceFunction<PositionReport>`
2. **New Operators**: Extend `KeyedProcessFunction` or `ProcessFunction`
3. **New Sinks**: Use Flink's connector framework

## Performance

- **Throughput**: Handles thousands of position reports per second
- **Latency**: Sub-second processing from ingestion to Kafka
- **State**: Minimal per-vessel state (last position, timer)
- **Checkpointing**: Enabled every 60 seconds for fault tolerance

## Future Enhancements

- Risk scoring based on dark period patterns
- Pattern detection (protected zones, rendezvous, border evasion)
- Multiple data source aggregation
- Real-time alerting
- Historical analysis
