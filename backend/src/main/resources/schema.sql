-- AIS Dark Vessel Tracker - PostgreSQL Schema
-- This schema supports vessel tracking, dark period analysis, alerts, and user management

-- Enable PostGIS extension for geographic data types
CREATE EXTENSION IF NOT EXISTS postgis;

-- Vessel registry
CREATE TABLE IF NOT EXISTS vessels (
    id BIGSERIAL PRIMARY KEY,
    mmsi VARCHAR(9) UNIQUE NOT NULL,
    name VARCHAR(255),
    type VARCHAR(50),
    first_seen TIMESTAMP,
    last_seen TIMESTAMP,
    last_latitude DOUBLE PRECISION,
    last_longitude DOUBLE PRECISION,
    high_priority BOOLEAN DEFAULT FALSE
);

CREATE INDEX IF NOT EXISTS idx_vessels_mmsi ON vessels(mmsi);
CREATE INDEX IF NOT EXISTS idx_vessels_last_seen ON vessels(last_seen);

-- Vessel classification history
CREATE TABLE IF NOT EXISTS vessel_classifications (
    id BIGSERIAL PRIMARY KEY,
    mmsi VARCHAR(9) NOT NULL,
    ship_type INT,
    ship_type_name VARCHAR(50),
    classified_at TIMESTAMP,
    FOREIGN KEY (mmsi) REFERENCES vessels(mmsi)
);

CREATE INDEX IF NOT EXISTS idx_mmsi_time ON vessel_classifications(mmsi, classified_at);

-- Protected zones (marine reserves, EEZs)
CREATE TABLE IF NOT EXISTS protected_zones (
    id BIGSERIAL PRIMARY KEY,
    zone_name VARCHAR(255),
    zone_type VARCHAR(50), -- 'marine_reserve', 'eez', 'restricted'
    geometry GEOMETRY(POLYGON, 4326)
);

CREATE INDEX IF NOT EXISTS idx_geometry ON protected_zones USING GIST(geometry);

-- Users and authentication
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    role VARCHAR(20) NOT NULL, -- 'administrator', 'analyst', 'viewer'
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP,
    last_login TIMESTAMP
);

-- Alerts
CREATE TABLE IF NOT EXISTS alerts (
    id BIGSERIAL PRIMARY KEY,
    mmsi VARCHAR(9),
    risk_score DOUBLE PRECISION,
    description TEXT,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    status VARCHAR(20), -- 'active', 'acknowledged', 'resolved'
    created_at TIMESTAMP,
    acknowledged_at TIMESTAMP,
    acknowledged_by BIGINT REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_status_score ON alerts(status, risk_score);

-- Session tokens
CREATE TABLE IF NOT EXISTS sessions (
    token VARCHAR(255) PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    created_at TIMESTAMP,
    expires_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_user_expires ON sessions(user_id, expires_at);

-- Audit log
CREATE TABLE IF NOT EXISTS audit_log (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    action VARCHAR(100),
    entity_type VARCHAR(50),
    entity_id BIGINT,
    details TEXT,
    timestamp TIMESTAMP
);

-- Alert rules configuration
CREATE TABLE IF NOT EXISTS alert_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_name VARCHAR(255),
    vessel_types INT[], -- Array of ship type codes
    geographic_area GEOMETRY(POLYGON, 4326),
    pattern_types TEXT[],
    min_risk_score INT,
    active BOOLEAN DEFAULT TRUE
);
