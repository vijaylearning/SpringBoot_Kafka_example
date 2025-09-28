# Kafka Microservices Multi-Module Project

A comprehensive Spring Boot multi-module project demonstrating event-driven microservices architecture using Apache Kafka, Docker, and modern Spring technologies.

## 🏗️ Architecture Overview

This project implements a complete microservices ecosystem with:

### Services
- **Order Service** (Port 8080) - REST API for order management, Kafka producer
- **Inventory Service** (Port 8081) - Inventory management, Kafka consumer  
- **Notification Service** (Port 8088) - Email/SMS notifications, multi-topic consumer
- **API Gateway** (Port 8090) - Single entry point using Spring Cloud Gateway
- **Kafka Common** - Shared models, configurations, and utilities

### Infrastructure
- **Apache Kafka** - Event streaming platform
- **Apache Zookeeper** - Kafka coordination
- **H2 Database** - In-memory database for each service
- **Docker Compose** - Container orchestration

## 📋 Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **Docker** and **Docker Compose**
- **Git**

## 🚀 Quick Start

### Option 1: Complete System (Recommended)
```bash
# Clone and build
git clone <repository-url>
cd kafka-microservices-multimodule

# Build and run everything
./scripts/run-full.sh

# Test the system
./scripts/test-demo.sh
```

### Option 2: Local Development
```bash
# Start infrastructure only
./scripts/run-local.sh

# Run services individually (in separate terminals)
cd order-service && mvn spring-boot:run
cd inventory-service && mvn spring-boot:run  
cd notification-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
```

## 🧪 Testing the System

### Create Orders via API Gateway
```bash
# Through API Gateway (Port 8090)
curl -X POST http://localhost:8090/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "LAPTOP-123",
    "customerId": "CUSTOMER-456",
    "quantity": 2,
    "price": 1299.99
  }'

# Check inventory
curl http://localhost:8090/api/inventory

# View processed orders
curl http://localhost:8090/api/inventory/processed-orders
```

### Direct Service Access
```bash
# Order Service (Port 8080)
curl http://localhost:8080/api/orders

# Inventory Service (Port 8081)  
curl http://localhost:8081/api/inventory

# Service Health Checks
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8090/actuator/health
```

## 📊 Monitoring

### Check Kafka Activity
```bash
# Run monitoring script
./scripts/monitor.sh

# Monitor messages in real-time
docker exec kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic order-events \
  --from-beginning

# Check consumer lag
docker exec kafka kafka-consumer-groups \
  --bootstrap-server localhost:9092 \
  --group inventory-group \
  --describe
```

### View Service Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f order-service
docker-compose logs -f inventory-service
docker-compose logs -f notification-service
```

## 🏗️ Project Structure

```
kafka-microservices-multimodule/
├── pom.xml                     # Parent POM
├── kafka-common/               # Shared module
│   ├── src/main/java/com/demo/common/
│   │   ├── model/             # Shared models (Order, InventoryEvent)
│   │   └── config/            # Kafka topics constants
│   └── pom.xml
├── order-service/             # Order management service
│   ├── src/main/java/com/demo/orderservice/
│   │   ├── controller/        # REST controllers
│   │   ├── service/          # Business logic
│   │   ├── entity/           # JPA entities
│   │   ├── repository/       # Data repositories
│   │   └── config/           # Kafka producer config
│   └── pom.xml
├── inventory-service/         # Inventory management service
│   ├── src/main/java/com/demo/inventoryservice/
│   │   ├── controller/       # REST controllers
│   │   ├── service/          # Business logic + Kafka consumer
│   │   ├── entity/           # JPA entities
│   │   ├── repository/       # Data repositories
│   │   └── config/           # Kafka consumer config
│   └── pom.xml
├── notification-service/      # Notification service
│   ├── src/main/java/com/demo/notificationservice/
│   │   └── service/          # Kafka consumers for notifications
│   └── pom.xml
├── api-gateway/              # API Gateway
│   ├── src/main/java/com/demo/gateway/
│   │   └── config/           # Gateway routing config
│   └── pom.xml
├── docker/                   # Docker configurations
│   ├── docker-compose.yml    # Full system
│   ├── docker-compose-local.yml # Infrastructure only
│   └── Dockerfile.service    # Service Dockerfile
└── scripts/                  # Utility scripts
    ├── build.sh
    ├── run-full.sh
    ├── run-local.sh
    ├── test-demo.sh
    └── monitor.sh
```

## 🔄 Event Flow

1. **Order Creation**
   - Client creates order via REST API
   - Order Service saves to database
   - Order Service publishes `OrderEvent` to `order-events` topic

2. **Inventory Processing**
   - Inventory Service consumes `OrderEvent`
   - Reserves/releases/consumes inventory based on order status
   - Publishes `InventoryEvent` to `inventory-events` topic

3. **Notifications**
   - Notification Service consumes both `OrderEvent` and `InventoryEvent`
   - Sends appropriate notifications (email/SMS simulation)

## 🛠️ Development

### Building Individual Modules
```bash
# Build all modules
mvn clean install

# Build specific module
mvn clean install -pl order-service -am

# Run tests
mvn test

# Skip tests
mvn clean install -DskipTests
```

### Adding New Services
1. Create new module directory
2. Add module to parent `pom.xml`
3. Create service-specific `pom.xml` with parent reference
4. Add dependency on `kafka-common` if needed
5. Update Docker Compose and gateway routing

### Database Access
Each service has H2 console enabled:
- Order Service: http://localhost:8080/h2-console
- Inventory Service: http://localhost:8081/h2-console

Connection details:
- URL: `jdbc:h2:mem:[servicename]db`
- Username: `sa`
- Password: `password`

## 🔧 Configuration

### Environment Variables
- `SPRING_KAFKA_BOOTSTRAP_SERVERS` - Kafka bootstrap servers
- `SPRING_PROFILES_ACTIVE` - Active Spring profiles
- `EMAIL_USERNAME` - Email service username (notification-service)
- `EMAIL_PASSWORD` - Email service password (notification-service)

### Profiles
- `default` - Local development
- `docker` - Docker environment

## 🎯 Key Features Demonstrated

### Spring Boot & Microservices
- Multi-module Maven project structure
- Service-to-service communication via events
- RESTful API design with proper error handling
- Database integration with JPA/Hibernate
- Actuator for monitoring and health checks

### Apache Kafka Integration  
- Producer and Consumer implementations
- Multiple consumer groups
- Topic-based event routing
- Error handling and dead letter queues
- Offset management and acknowledgments

### DevOps & Deployment
- Docker containerization
- Docker Compose orchestration
- Shell scripts for automation
- Environment-based configuration
- Health checks and monitoring

### Enterprise Patterns
- API Gateway pattern
- Event-driven architecture
- Domain-driven design (DDD)
- Repository pattern
- Configuration management

## 🚨 Troubleshooting

### Common Issues

**Kafka Connection Issues**
```bash
# Check if Kafka is running
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list

# Restart Kafka
docker-compose restart kafka
```

**Port Conflicts**
```bash
# Check what's using the port
netstat -tulpn | grep :8080

# Kill process using port
kill -9 $(lsof -ti:8080)
```

**Build Issues**
```bash
# Clean build
mvn clean install -DskipTests

# Clear Maven cache
rm -rf ~/.m2/repository
```

### Logs and Debugging
```bash
# Increase log level
export LOGGING_LEVEL_COM_DEMO=DEBUG

# View Kafka consumer lag
./scripts/monitor.sh

# Check service health
curl http://localhost:8090/actuator/health
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Spring Boot and Spring Cloud teams
- Apache Kafka community
- Docker and containerization ecosystem
- Open source contributors

---

**Happy Coding! 🚀**

For questions or support, please open an issue or contact the maintainers.
