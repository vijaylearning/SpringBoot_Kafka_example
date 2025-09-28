#!/bin/bash

echo "📊 Kafka Monitoring"
echo "=================="

echo "📋 Available Kafka topics:"
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list

echo ""
echo "🔍 Consumer groups:"
docker exec kafka kafka-consumer-groups --bootstrap-server localhost:9092 --list

echo ""
echo "📈 Consumer group details:"
docker exec kafka kafka-consumer-groups     --bootstrap-server localhost:9092     --group inventory-group     --describe

echo ""
echo "📈 Notification group details:"
docker exec kafka kafka-consumer-groups     --bootstrap-server localhost:9092     --group notification-group     --describe

echo ""
echo "🎧 To monitor messages in real-time, run:"
echo "  docker exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic order-events --from-beginning"
echo "  docker exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic inventory-events --from-beginning"
