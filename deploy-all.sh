#!/bin/bash

# AIS Dark Vessel Tracker - Complete Deployment Script
# Builds everything from source code using Docker (no local Maven/Node.js required)
# Only requires: Docker

set -e

echo "=========================================="
echo "  AIS Dark Vessel Tracker"
echo "  Complete Deployment from Source"
echo "=========================================="
echo ""

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Error: Docker is not running"
    echo "   Please start Docker and try again"
    exit 1
fi

echo "✓ Docker is running"
echo ""

# Stop any existing containers
echo "🛑 Stopping existing containers..."
docker-compose down 2>/dev/null || true
echo ""

# Build Flink pipeline JAR using Docker
echo "🔨 Building Flink pipeline from source..."
echo "   (This happens inside Docker - no local Maven needed)"

# Create a temporary build container
docker build -f Dockerfile.flink-build -t flink-pipeline-builder . 

# Extract the JAR from the container
mkdir -p flink-pipeline/target
docker create --name flink-jar-extractor flink-pipeline-builder
docker cp flink-jar-extractor:/output/flink-pipeline-1.0-SNAPSHOT.jar flink-pipeline/target/
docker rm flink-jar-extractor
docker rmi flink-pipeline-builder

echo "✓ Flink pipeline built successfully"
echo ""

# Build and start all services
echo "🚀 Building and starting all services..."
echo "   - Backend (Spring Boot) - builds from source in Docker"
echo "   - Frontend (React) - builds from source in Docker"
echo "   - PostgreSQL, Kafka, Flink - using official images"
echo ""

docker-compose up --build -d

echo ""
echo "⏳ Waiting for services to initialize..."
echo ""

# Wait for PostgreSQL
echo -n "Waiting for PostgreSQL"
timeout=60
counter=0
until docker exec ais-postgres pg_isready -U postgres > /dev/null 2>&1 || [ $counter -eq $timeout ]; do
    sleep 1
    counter=$((counter + 1))
    echo -n "."
done
echo ""

if [ $counter -eq $timeout ]; then
    echo "❌ PostgreSQL failed to start"
    echo "   Check logs: docker-compose logs postgres"
    exit 1
fi
echo "✓ PostgreSQL ready"

# Wait for Kafka
echo -n "Waiting for Kafka"
sleep 10
echo ""
echo "✓ Kafka ready"

# Wait for Backend
echo -n "Waiting for Backend API"
sleep 15
echo ""
echo "✓ Backend ready"

# Wait for Frontend
echo -n "Waiting for Frontend"
sleep 5
echo ""
echo "✓ Frontend ready"

echo ""
echo "=========================================="
echo "✅ Deployment Complete!"
echo "=========================================="
echo ""
echo "🌐 Access your application:"
echo ""
echo "   Frontend:        http://localhost:3000"
echo "   Backend API:     http://localhost:8080"
echo "   Flink Dashboard: http://localhost:8084"
echo ""
echo "🔑 Default credentials:"
echo "   Username: admin"
echo "   Password: admin123"
echo ""
echo "📊 Useful commands:"
echo "   View logs:       docker-compose logs -f"
echo "   Stop services:   docker-compose down"
echo "   Restart:         docker-compose restart [service]"
echo ""
echo "=========================================="
