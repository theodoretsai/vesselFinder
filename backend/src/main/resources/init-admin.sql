-- Initialize admin user
-- This script creates the default admin user with password "123"

-- Enable pgcrypto extension for password hashing
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Insert admin user with BCrypt-hashed password
INSERT INTO users (username, password_hash, email, role, active, created_at)
VALUES (
    'admin',
    crypt('123', gen_salt('bf', 12)),
    'admin@ais-tracker.com',
    'ADMIN',
    true,
    NOW()
)
ON CONFLICT (username) DO NOTHING;
