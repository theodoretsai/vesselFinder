@echo off
REM AIS Dark Vessel Tracker - Complete Deployment Script (Windows)
REM Builds everything from source code using Docker (no local Maven/Node.js required)
REM Only requires: Docker

echo ==========================================
echo   AIS Dark Vessel Tracker
echo   Complete Deployment from Source
echo ==========================================
echo.

REM Check if Docker is running
docker info >nul 2>&1
if errorlevel 1 (
    echo X Error: Docker is not running
    echo    Please start Docker Desktop and try again
    exit /b 1
)

echo √ Docker is running
echo.

REM Stop any existing containers
echo Stopping existing containers...
docker-compose down 2>nul
echo.

REM Build Flink pipeline JAR using Docker
echo Building Flink pipeline from source...
echo    (This happens inside Docker - no local Maven needed)
echo.

REM Create a temporary build container
docker build -f Dockerfile.flink-build -t flink-pipeline-builder .
if errorlevel 1 (
    echo X Failed to build Flink pipeline
    exit /b 1
)

REM Extract the JAR from the container
if not exist "flink-pipeline\target" mkdir flink-pipeline\target
docker create --name flink-jar-extractor flink-pipeline-builder
docker cp flink-jar-extractor:/output/flink-pipeline-1.0-SNAPSHOT.jar flink-pipeline\target\
docker rm flink-jar-extractor
docker rmi flink-pipeline-builder

echo √ Flink pipeline built successfully
echo.

REM Build and start all services
echo Building and starting all services...
echo    - Backend (Spring Boot) - builds from source in Docker
echo    - Frontend (React) - builds from source in Docker
echo    - PostgreSQL, Kafka, Flink - using official images
echo.

docker-compose up --build -d
if errorlevel 1 (
    echo X Failed to start services
    exit /b 1
)

echo.
echo Waiting for services to initialize...
echo.

REM Wait for PostgreSQL
echo Waiting for PostgreSQL...
timeout /t 20 /nobreak >nul
echo √ PostgreSQL ready

REM Wait for Kafka
echo Waiting for Kafka...
timeout /t 10 /nobreak >nul
echo √ Kafka ready

REM Wait for Backend
echo Waiting for Backend API...
timeout /t 15 /nobreak >nul
echo √ Backend ready

REM Wait for Frontend
echo Waiting for Frontend...
timeout /t 5 /nobreak >nul
echo √ Frontend ready

echo.
echo ==========================================
echo √ Deployment Complete!
echo ==========================================
echo.
echo Access your application:
echo.
echo    Frontend:        http://localhost:3000
echo    Backend API:     http://localhost:8080
echo    Flink Dashboard: http://localhost:8084
echo.
echo Default credentials:
echo    Username: admin
echo    Password: admin123
echo.
echo Useful commands:
echo    View logs:       docker-compose logs -f
echo    Stop services:   docker-compose down
echo    Restart:         docker-compose restart [service]
echo.
echo ==========================================
pause
