#!/bin/bash

echo "🚀 Building Kafka Microservices Multi-Module Project"
echo "================================================="

# Clean and build the project
echo "📦 Building all modules..."
mvn clean install -DskipTests

if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
    echo ""
    echo "📋 Available commands:"
    echo "  ./scripts/run-local.sh     - Run only Kafka infrastructure"
    echo "  ./scripts/run-full.sh      - Run complete system with Docker"
    echo "  ./scripts/test-demo.sh     - Run demo tests"
    echo "  ./scripts/monitor.sh       - Monitor Kafka topics and services"
else
    echo "❌ Build failed!"
    exit 1
fi
