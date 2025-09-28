#!/bin/bash

echo "🐳 Starting Complete System with Docker"
echo "======================================"

# Build the project first
./scripts/build.sh

if [ $? -ne 0 ]; then
    echo "❌ Build failed, cannot proceed"
    exit 1
fi

# Start all services
cd docker
docker-compose up --build -d

echo "⏳ Waiting for all services to be ready..."
sleep 30

# Health check
echo "🏥 Checking service health..."

services=("order-service:8080" "inventory-service:8081" "notification-service:8088" "api-gateway:8090")

for service in "${services[@]}"; do
    name=${service%:*}
    port=${service#*:}

    if curl -s http://localhost:$port/actuator/health > /dev/null; then
        echo "✅ $name is healthy"
    else
        echo "⚠️  $name may not be ready yet"
    fi
done

echo ""
echo "🎉 System is running!"
echo "📊 Access points:"
echo "  API Gateway:        http://localhost:8090"
echo "  Order Service:      http://localhost:8080"
echo "  Inventory Service:  http://localhost:8081"
echo "  Notification Service: http://localhost:8088"
echo ""
echo "🧪 Test the system:"
echo "  ./scripts/test-demo.sh"
