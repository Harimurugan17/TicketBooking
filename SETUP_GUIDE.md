# Ticket Booking Application - Setup Guide with Fixes

## Overview
This guide explains how to set up the ticket booking application with all the fixes applied.

## Prerequisites
- Java 17 or higher
- Docker & Docker Compose
- Git
- Your favorite IDE (IntelliJ IDEA, VS Code, Eclipse)

## Fixed Issues Summary

### 1. **Security Improvements**
- ✅ Fixed JwtAuthFilter to handle malformed tokens gracefully
- ✅ Removed redundant security configuration
- ✅ Added proper exception handling in JWT processing

### 2. **Configuration Improvements**
- ✅ Externalized sensitive configuration (DB password, JWT secret)
- ✅ Added environment variable support
- ✅ Fixed cache configuration to use Redis
- ✅ Added production profile

### 3. **Infrastructure Improvements**
- ✅ Added MySQL to docker-compose for complete setup
- ✅ Added data volumes for persistence
- ✅ Added health checks for all services

### 4. **Frontend Improvements**
- ✅ Fixed hardcoded API base URL to use relative URLs
- ✅ Added global error handlers
- ✅ Improved error messages

### 5. **Performance Improvements**
- ✅ Added caching to EventService
- ✅ Configured Redis caching properly

## Setup Instructions

### Step 1: Apply the Fixed Files

Replace the following files in your project with the fixed versions:

```bash
# Navigate to your project directory
cd ticket-booking-fixed

# Backup original files (optional but recommended)
cp src/main/java/com/ticketbooking/config/SecurityConfig.java src/main/java/com/ticketbooking/config/SecurityConfig.java.bak
cp src/main/java/com/ticketbooking/security/JwtAuthFilter.java src/main/java/com/ticketbooking/security/JwtAuthFilter.java.bak
cp src/main/resources/static/api.js src/main/resources/static/api.js.bak
cp src/main/resources/application.yml src/main/resources/application.yml.bak
cp docker-compose.yml docker-compose.yml.bak

# Copy the fixed files
# (You'll need to manually copy the content from the fixed files provided)
```

### Step 2: Set Up Environment Variables

```bash
# Copy the example environment file
cp .env.example .env

# Edit .env and update with your actual values
nano .env
```

**IMPORTANT:** For production, generate a new JWT secret:
```bash
openssl rand -base64 64
```

### Step 3: Start Infrastructure Services

```bash
# Start all services (MySQL, Redis, Kafka, Zookeeper)
docker compose up -d

# Verify all services are running
docker compose ps

# Check service health
docker compose logs mysql
docker compose logs redis
docker compose logs kafka
```

### Step 4: Build and Run the Application

```bash
# Build the project
./gradlew clean build

# Run the application
./gradlew bootRun

# Or run with production profile
./gradlew bootRun --args='--spring.profiles.active=production'
```

### Step 5: Verify the Application

1. **Check application startup**:
   - Look for "Started TicketBookingApplication" in the logs
   - No errors related to database, Redis, or Kafka

2. **Access Swagger UI**:
   - Open: http://localhost:8081/swagger-ui.html
   - You should see all API endpoints

3. **Test Authentication**:
   ```bash
   # Register a new user
   curl -X POST http://localhost:8081/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{
       "email": "test@example.com",
       "password": "Test123!",
       "fullName": "Test User",
       "phone": "1234567890"
     }'

   # Login with the admin account
   curl -X POST http://localhost:8081/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{
       "email": "admin@ticketbooking.com",
       "password": "admin123"
     }'
   ```

4. **Access Frontend**:
   - Open: http://localhost:8081/
   - Login with admin@ticketbooking.com / admin123
   - Browse events, make bookings

### Step 6: Run Tests

```bash
# Run all tests
./gradlew test

# View test report
open build/reports/tests/test/index.html
```

## Configuration Options

### Database Configuration
```bash
# Use environment variables
export DB_URL="jdbc:mysql://localhost:3306/ticketdb"
export DB_USERNAME="root"
export DB_PASSWORD="your_secure_password"
```

### Redis Configuration
```bash
export REDIS_HOST="localhost"
export REDIS_PORT="6379"
export CACHE_TYPE="redis"  # or "simple" for in-memory cache
```

### JWT Configuration
```bash
export JWT_SECRET="your_secure_jwt_secret_key"
export JWT_EXPIRY_MS="86400000"  # 24 hours in milliseconds
```

## Production Deployment

### 1. Environment Setup
```bash
# Create production .env file
cp .env.example .env.production

# Update with production values
nano .env.production
```

### 2. Build Production JAR
```bash
./gradlew clean build -x test
```

### 3. Run with Production Profile
```bash
java -jar build/libs/ticket-booking-1.0.0.jar \
  --spring.profiles.active=production \
  --spring.config.location=file:./application-production.yml
```

### 4. Docker Deployment (Recommended)
```bash
# Build Docker image
docker build -t ticket-booking:1.0.0 .

# Run with docker-compose
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

## Monitoring & Maintenance

### Health Checks
```bash
# Application health
curl http://localhost:8081/actuator/health

# Database connection
docker compose exec mysql mysqladmin ping -u root -p

# Redis connection
docker compose exec redis redis-cli ping

# Kafka status
docker compose exec kafka kafka-broker-api-versions --bootstrap-server localhost:9092
```

### Logs
```bash
# View application logs
tail -f logs/application.log

# View Docker service logs
docker compose logs -f mysql
docker compose logs -f redis
docker compose logs -f kafka
```

### Database Migrations
```bash
# Flyway will automatically run migrations on startup
# To manually repair migrations:
./gradlew flywayRepair

# To see migration status:
./gradlew flywayInfo
```

## Troubleshooting

### Issue: Cannot connect to MySQL
**Solution:**
```bash
# Check if MySQL is running
docker compose ps mysql

# Check MySQL logs
docker compose logs mysql

# Verify credentials
docker compose exec mysql mysql -u root -p
```

### Issue: Redis connection timeout
**Solution:**
```bash
# Check Redis status
docker compose ps redis

# Test Redis connection
docker compose exec redis redis-cli ping

# If Redis is not available, use in-memory cache:
export CACHE_TYPE=simple
```

### Issue: JWT token invalid
**Solution:**
- Check if JWT secret is consistent across restarts
- Verify token expiry time
- Clear browser localStorage and login again

### Issue: Kafka not receiving messages
**Solution:**
```bash
# Check Kafka logs
docker compose logs kafka

# List topics
docker compose exec kafka kafka-topics --bootstrap-server localhost:9092 --list

# Restart Kafka
docker compose restart kafka zookeeper
```

## Performance Tuning

### Database Connection Pool
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
```

### Redis Cache TTL
```yaml
spring:
  cache:
    redis:
      time-to-live: 3600000  # 1 hour
```

### JVM Options
```bash
java -jar -Xms512m -Xmx2g -XX:+UseG1GC app.jar
```

## Security Checklist

- [ ] Change default admin password
- [ ] Update JWT secret key
- [ ] Enable HTTPS in production
- [ ] Configure proper CORS origins
- [ ] Set up firewall rules
- [ ] Enable database SSL
- [ ] Configure rate limiting
- [ ] Set up monitoring and alerting
- [ ] Regular security updates
- [ ] Backup strategy in place

## Support & Maintenance

### Regular Maintenance Tasks
1. Monitor database size and performance
2. Check Redis memory usage
3. Review Kafka topic retention
4. Monitor application logs for errors
5. Keep dependencies up to date
6. Regular database backups
7. Security patches

### Backup Strategy
```bash
# Database backup
docker compose exec mysql mysqldump -u root -p ticketdb > backup-$(date +%Y%m%d).sql

# Restore database
docker compose exec -T mysql mysql -u root -p ticketdb < backup-20250224.sql
```

## Additional Resources

- Spring Boot Documentation: https://docs.spring.io/spring-boot/docs/current/reference/html/
- Spring Security: https://docs.spring.io/spring-security/reference/
- Kafka Documentation: https://kafka.apache.org/documentation/
- Redis Documentation: https://redis.io/documentation
- MySQL Documentation: https://dev.mysql.com/doc/

## Contact & Support

For issues or questions, please:
1. Check this setup guide
2. Review the error analysis document
3. Check application logs
4. Review Spring Boot documentation
