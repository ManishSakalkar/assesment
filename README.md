# Payment Bank Microservices

This repository contains the complete microservices architecture for the Payment Bank platform, fully containerized using Docker. 

## Prerequisites
- **Docker**: Must be installed and running on your machine.
- **Docker Compose**: Usually comes pre-installed with Docker Desktop.

## Services Included
1. **API Gateway**: Exposed on port `8080`
2. **Auth Service**: Exposed on port `8081`
3. **Payment Service**: Exposed on port `8083`
4. **User Service**: Exposed on port `8084`
5. **Order Service**: Exposed on port `8085`
6. **Notification Service**: Exposed on port `8086`

**Infrastructure Services:**
- MySQL Database (`jio_auth_db` and `jio_payment_db` automatically initialized) (Port: `3306`)
- Kafka (Port: `9092`)
- Zookeeper (Port: `2181`)

## Execution Steps

To run the entire system locally, simply open a terminal in the root directory (where the `docker-compose.yml` file is located) and run:

```bash
docker-compose up -d --build
```

### What this command does:
1. **Builds** the Docker image for each Java Spring Boot microservice automatically using Maven inside the container (you don't even need Java or Maven installed on your host machine!).
2. **Starts** the infrastructure containers (MySQL, Zookeeper, Kafka) first.
3. **Waits** for MySQL to become fully healthy and Kafka to start.
4. **Starts** all the microservices, dynamically overriding their database URLs and Kafka broker paths to communicate with each other inside the Docker network.

### Useful Commands
- To view the logs of all services:
  ```bash
  docker-compose logs -f
  ```
- To view the logs of a specific service (e.g. auth-service):
  ```bash
  docker-compose logs -f auth-service
  ```
- To shut down the entire system:
  ```bash
  docker-compose down
  ```
- To shut down and wipe the database volumes completely:
  ```bash
  docker-compose down -v
  ```
