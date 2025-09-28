#!/bin/bash

echo "🧪 Running Demo Tests"
echo "==================="

BASE_URL="http://localhost:8090"  # API Gateway
ORDER_URL="$BASE_URL/api/orders"
INVENTORY_URL="$BASE_URL/api/inventory"

echo "1️⃣ Creating test orders..."

# Create multiple orders
orders=(
    '{"productId": "LAPTOP-123", "customerId": "CUSTOMER-001", "quantity": 2, "price": 1299.99}'
    '{"productId": "MOUSE-456", "customerId": "CUSTOMER-002", "quantity": 5, "price": 29.99}'
    '{"productId": "KEYBOARD-789", "customerId": "CUSTOMER-003", "quantity": 1, "price": 79.99}'
    '{"productId": "MONITOR-101", "customerId": "CUSTOMER-004", "quantity": 3, "price": 299.99}'
)

for order in "${orders[@]}"; do
    echo "Creating order: $order"
    curl -X POST $ORDER_URL          -H "Content-Type: application/json"          -d "$order" | jq '.'
    echo ""
    sleep 2
done

echo "2️⃣ Checking inventory status..."
curl -s $INVENTORY_URL | jq '.data[] | {productId: .productId, available: .availableQuantity, reserved: .reservedQuantity}'

echo ""
echo "3️⃣ Checking processed orders..."
curl -s $INVENTORY_URL/processed-orders | jq '.count'

echo ""
echo "✅ Demo completed! Check the logs to see the event flow:"
echo "  docker-compose logs -f order-service"
echo "  docker-compose logs -f inventory-service"
echo "  docker-compose logs -f notification-service"
