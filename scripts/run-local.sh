#!/bin/bash

echo "🏃 Starting Kafka Infrastructure (Local Development)"
echo "=================================================="

# Start only Kafka and Zookeeper
cd docker
docker-compose -f docker-compose-local.yml up -d

echo "⏳ Waiting for Kafka to be ready..."
sleep 10

# Check if Kafka is running
if docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list > /dev/null 2>&1; then
    echo "✅ Kafka is ready!"
    echo ""
    echo "🎯 You can now run the Spring Boot services individually:"
    echo "  cd order-service && mvn spring-boot:run"
    echo "  cd inventory-service && mvn spring-boot:run"
    echo "  cd notification-service && mvn spring-boot:run"
    echo "  cd api-gateway && mvn spring-boot:run"
    echo ""
    echo "🔍 Monitor with:"
    echo "  ./scripts/monitor.sh"
else
    echo "❌ Kafka failed to start"
    exit 1
fi
