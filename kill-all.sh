#!/bin/bash

# AIS Dark Vessel Tracker - Nuclear Kill Script (macOS/Linux)
# This script forcefully stops ALL containers and removes ALL data
# WARNING: This will delete all database data!

echo "=========================================="
echo "⚠️  NUCLEAR OPTION - KILL EVERYTHING ⚠️"
echo "=========================================="
echo ""
echo "This will:"
echo "  - Stop all Docker containers"
echo "  - Remove all volumes (DELETE ALL DATA)"
echo "  - Remove orphaned containers"
echo "  - Clean up networks"
echo ""
echo "⚠️  WARNING: ALL DATABASE DATA WILL BE LOST!"
echo ""
echo "Press Ctrl+C to cancel, or Enter to continue..."
read -r

echo ""
echo "🛑 Stopping and removing all services..."
docker-compose down -v --remove-orphans

echo ""
echo "🧹 Cleaning up Docker resources..."

# Remove any stopped containers
echo "Removing stopped containers..."
docker container prune -f 2>/dev/null || true

# Remove dangling images
echo "Removing dangling images..."
docker image prune -f 2>/dev/null || true

# Remove unused networks
echo "Removing unused networks..."
docker network prune -f 2>/dev/null || true

echo ""
echo "=========================================="
echo "✅ Complete Cleanup Finished"
echo "=========================================="
echo ""
echo "All services stopped and data removed."
echo "Next deployment will start fresh."
echo ""
echo "To deploy again, run:"
echo "  ./deploy.sh"
echo ""
echo "=========================================="
