# Ticket Booking Application - FIXED VERSION ✅

Spring Boot 3 + Kafka ticket booking platform with JWT auth, Redis caching, Flyway migrations, and Docker Compose infrastructure.

## 🆕 What's Fixed in This Version

This version includes important bug fixes and improvements:

1. ✅ **JWT Security** - Fixed exception handling for malformed tokens
2. ✅ **Configuration Security** - Externalized sensitive data to environment variables
3. ✅ **Frontend Portability** - Fixed hardcoded API URLs to work in any environment
4. ✅ **Infrastructure** - Added MySQL to docker-compose for complete setup
5. ✅ **Performance** - Added Redis caching to EventService
6. ✅ **Security Config** - Removed redundant authorization rules

📖 **For detailed information about the fixes, see:**
- `QUICK_REFERENCE.md` - Quick overview of all changes
- `FIXES_APPLIED.md` - Detailed analysis of issues and fixes
- `SETUP_GUIDE.md` - Complete setup and deployment guide

---

## Prerequisites

| Tool | Version |
|---|---|
| Java | 17+ |
| Docker & Docker Compose | 24+ |
| Gradle | via `./gradlew` wrapper |

---

## Quick Start

### 1. Start all infrastructure
```bash
docker compose up -d
```
Starts: **MySQL 8** on `3306`, **Redis 7** on `6379`, **Kafka** on `9092`.

### 2. Run the application
```bash
./gradlew bootRun
```
App starts on **http://localhost:8081**

### 3. Explore the API
Open **http://localhost:8081/swagger-ui.html**

---

## Default Admin Account
| Field | Value |
|---|---|
| Email | `admin@ticketbooking.com` |
| Password | `admin123` |

Login via `POST /api/auth/login`, copy the token, click **Authorize** in Swagger UI.

---

## Key Endpoints

| Method | URL | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register |
| POST | `/api/auth/login` | Public | Login → JWT |
| GET | `/api/events?keyword=&city=` | Public | Search events |
| GET | `/api/events/{id}/seats` | Public | Seat availability |
| POST | `/api/bookings` | USER | Book tickets |
| DELETE | `/api/bookings/{id}` | USER | Cancel booking |
| GET | `/api/users/me/bookings` | USER | Order history |
| POST | `/api/admin/events` | ADMIN | Create event |
| PUT | `/api/admin/events/{id}` | ADMIN | Update event |
| DELETE | `/api/admin/events/{id}` | ADMIN | Cancel event |

---

## Running Tests
```bash
# All tests
./gradlew test

# With report
./gradlew test && open build/reports/tests/test/index.html
```

---

## Project Structure

```
src/main/java/com/ticketbooking/
├── config/          # SecurityConfig, RedisConfig, JpaConfig, OpenApiConfig
├── controller/      # AuthController, UserController, EventController, BookingController, AdminController
├── domain/
│   ├── entity/      # User, Venue, Event, Seat, Booking, Payment
│   ├── enums/       # Role, EventStatus, SeatStatus, BookingStatus, PaymentStatus
│   └── repository/  # Spring Data JPA repositories
├── dto/
│   ├── request/     # RegisterRequest, LoginRequest, CreateEventRequest, CreateBookingRequest
│   └── response/    # AuthResponse, EventResponse, SeatResponse, BookingResponse
├── exception/       # GlobalExceptionHandler, custom exceptions
├── kafka/
│   ├── event/       # BookingCreatedEvent, BookingCancelledEvent
│   ├── producer/    # BookingEventProducer
│   └── consumer/    # NotificationConsumer
├── security/        # JwtUtil, JwtAuthFilter, UserDetailsServiceImpl
└── service/         # UserService, EventService, SeatInventoryService, BookingService
```

---

## Stopping Services
```bash
docker compose down          # stop containers
docker compose down -v       # stop + delete volumes (resets DB)
```
