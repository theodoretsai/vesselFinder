-- TimescaleDB Initialization Script
-- This script enables TimescaleDB extension and creates the vessel positions hypertable

-- Enable TimescaleDB extension
CREATE EXTENSION IF NOT EXISTS timescaledb;

-- Create vessel_positions table for time-series position data
CREATE TABLE IF NOT EXISTS vessel_positions (
    time TIMESTAMPTZ NOT NULL,
    mmsi VARCHAR(20) NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    speed_over_ground DOUBLE PRECISION,
    course_over_ground DOUBLE PRECISION,
    vessel_name VARCHAR(255),
    ship_type INTEGER,
    valid BOOLEAN DEFAULT true,
    PRIMARY KEY (mmsi, time)
);

-- Convert to hypertable with 1-day chunks
SELECT create_hypertable('vessel_positions', 'time', 
    chunk_time_interval => INTERVAL '1 day',
    if_not_exists => TRUE
);

-- Create index for recent position queries
CREATE INDEX IF NOT EXISTS idx_vessel_positions_time_desc 
    ON vessel_positions (time DESC);

-- Create index for MMSI lookups
CREATE INDEX IF NOT EXISTS idx_vessel_positions_mmsi 
    ON vessel_positions (mmsi, time DESC);

-- Enable compression on vessel_positions
ALTER TABLE vessel_positions SET (
    timescaledb.compress,
    timescaledb.compress_segmentby = 'mmsi',
    timescaledb.compress_orderby = 'time DESC'
);

-- Add compression policy: compress data older than 7 days
SELECT add_compression_policy('vessel_positions', INTERVAL '7 days', if_not_exists => TRUE);

-- Add retention policy: drop data older than 90 days
SELECT add_retention_policy('vessel_positions', INTERVAL '90 days', if_not_exists => TRUE);

-- Create continuous aggregate for hourly vessel statistics
CREATE MATERIALIZED VIEW IF NOT EXISTS vessel_positions_hourly
WITH (timescaledb.continuous) AS
SELECT time_bucket('1 hour', time) AS bucket,
       COUNT(DISTINCT mmsi) AS vessel_count,
       AVG(speed_over_ground) AS avg_speed,
       COUNT(*) AS position_count
FROM vessel_positions
GROUP BY bucket
WITH NO DATA;

-- Add continuous aggregate policy: refresh every hour
SELECT add_continuous_aggregate_policy('vessel_positions_hourly',
    start_offset => INTERVAL '3 hours',
    end_offset => INTERVAL '1 hour',
    schedule_interval => INTERVAL '1 hour',
    if_not_exists => TRUE
);

-- Create index on continuous aggregate
CREATE INDEX IF NOT EXISTS idx_vessel_positions_hourly_bucket 
    ON vessel_positions_hourly (bucket DESC);

-- Log successful initialization
DO $$
BEGIN
    RAISE NOTICE 'TimescaleDB initialized successfully';
    RAISE NOTICE 'Hypertable vessel_positions created with 1-day chunks';
    RAISE NOTICE 'Compression policy: 7 days';
    RAISE NOTICE 'Retention policy: 90 days';
    RAISE NOTICE 'Continuous aggregate vessel_positions_hourly created';
END $$;
