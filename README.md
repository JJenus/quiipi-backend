# Quiipi Backend - Client Management API

Spring Boot backend for Quiipi client management software. Provides REST APIs for managing clients, projects, subscriptions, invoices, and more.

## 🚀 Features

### Authentication & Authorization
- JWT-based authentication
- Refresh token mechanism
- Role-based access control
- Secure password encryption
- Session management

### Client Management
- Full CRUD operations for clients
- Client status tracking (ACTIVE, INACTIVE, LEAD)
- Address management (billing/shipping)
- Client financial summaries
- Search and filter capabilities

### Project Management
- Project creation and tracking
- Milestone management
- Status tracking (PLANNING, IN_PROGRESS, ON_HOLD, COMPLETED, CANCELLED)
- Priority levels (LOW, MEDIUM, HIGH, CRITICAL)
- Budget and cost tracking
- Timeline management with deadline monitoring

### Subscription Management
- Track various subscription types (DOMAIN, HOSTING, SSL, EMAIL, TOOL, OTHER)
- Expiry date monitoring with configurable notifications
- Billing cycles (MONTHLY, QUARTERLY, SEMI_ANNUAL, YEARLY, ONE_TIME)
- Secure credential storage with encryption
- Auto-renewal tracking
- Provider management

### Invoice Management
- Professional invoice generation
- Multiple line items with quantities and discounts
- Tax calculations
- Payment tracking
- Status workflow (DRAFT, SENT, PAID, PARTIALLY_PAID, OVERDUE, CANCELLED)
- Payment recording (BANK_TRANSFER, CREDIT_CARD, PAYPAL, CASH)
- Automatic invoice numbering

### Dashboard & Analytics
- Real-time business metrics
- Revenue charts and trends
- Expiring items monitoring
- Project deadline tracking
- Pending balances overview

### Notification System
- Subscription expiry alerts
- Project deadline reminders
- Invoice overdue notifications
- Read/unread tracking
- Email integration ready

## 🛠️ Tech Stack

### Core Framework
- **Java 17** - Programming language
- **Spring Boot 4.0.2** - Application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Database access
- **Spring MVC** - REST API layer

### Database & Persistence
- **PostgreSQL** - Primary database
- **Hibernate** - ORM framework
- **H2 Database** - Development and testing

### Security
- **JWT** - Token-based authentication
- **BCrypt** - Password encoding
- **AES/GCM** - Sensitive data encryption

### API Documentation
- **OpenAPI 3.0** - API specification
- **Swagger UI** - Interactive API documentation
- **SpringDoc** - OpenAPI integration

### Utilities
- **Lombok** - Boilerplate code reduction
- **MapStruct** - Object mapping
- **Jackson** - JSON processing
- **jjwt** - JWT handling

### Development Tools
- **Maven** - Build and dependency management
- **Docker** - Containerization
- **Actuator** - Application monitoring

## 📁 Project Structure

```
src/main/java/com/quiipi/
├── audit/                 # Auditing components
├── config/                # Configuration classes
│   ├── DataInitializer.java    # Demo data setup
│   ├── JacksonConfig.java      # JSON configuration
│   ├── RedisConfig.java        # Redis configuration
│   └── SwaggerConfig.java      # OpenAPI configuration
├── controller/            # REST controllers
│   ├── AuthController.java
│   ├── ClientController.java
│   ├── DashboardController.java
│   ├── InvoiceController.java
│   ├── NotificationController.java
│   ├── ProjectController.java
│   ├── SubscriptionController.java
│   └── UserController.java
├── dto/                   # Data Transfer Objects
│   ├── request/          # Request DTOs
│   └── response/         # Response DTOs
├── entity/                # JPA entities
│   ├── enums/            # Enum definitions
│   └── *.java            # Entity classes
├── exception/             # Exception handling
│   ├── GlobalExceptionHandler.java
│   └── custom exceptions
├── mapper/                # MapStruct mappers
├── repository/            # Spring Data repositories
├── scheduler/             # Scheduled tasks
│   ├── SubscriptionExpiryScheduler.java
│   └── ProjectDeadlineScheduler.java
├── security/              # Security components
│   ├── JwtTokenProvider.java
│   ├── CustomUserDetailsService.java
│   └── SecurityConfig.java
├── service/               # Business logic
│   ├── AuthService.java
│   ├── ClientService.java
│   ├── DashboardService.java
│   ├── FinancialService.java
│   ├── InvoiceService.java
│   ├── NotificationService.java
│   ├── ProjectService.java
│   ├── SubscriptionService.java
│   └── UserService.java
└── util/                  # Utility classes
    ├── EncryptionUtil.java
    └── SecurityUtils.java
```

## 🚦 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.8+
- PostgreSQL 14+
- Docker (optional)

### Environment Setup

1. **Clone the repository**
```bash
git clone <repository-url>
cd quiipi-backend
```

2. **Configure database**
```bash
# Create PostgreSQL database
createdb quiipi_db

# Or use Docker
docker run --name quiipi-postgres -e POSTGRES_DB=quiipi_db \
  -e POSTGRES_USER=quiipi_user -e POSTGRES_PASSWORD=quiipi_pass \
  -p 5432:5432 -d postgres:14
```

3. **Build the application**
```bash
mvn clean install
```

4. **Run the application**
```bash
# Using Maven
mvn spring-boot:run

# Using Java
java -jar target/quiipi-backend-1.0.0.jar
```

## 🔧 Environment Variables

| Variable | Description | Required | Default |
|----------|-------------|----------|---------|
| `DB_URL` | Database JDBC URL | Yes | `jdbc:postgresql://localhost:5432/quiipi_db` |
| `DB_USERNAME` | Database username | Yes | `quiipi_user` |
| `DB_PASSWORD` | Database password | Yes | `quiipi_pass` |
| `JWT_SECRET` | JWT signing key (256-bit) | Yes | None |
| `ENCRYPTION_SECRET` | Data encryption key | Yes | None |
| `SERVER_PORT` | Server port | No | `8080` |
| `CORS_ALLOWED_ORIGINS` | Allowed CORS origins | No | `http://localhost:*` |

## 📚 API Documentation

Once the application is running, access the Swagger UI:

```
http://localhost:8080/api/swagger-ui.html
```

### Key Endpoints

#### Authentication
- `POST /auth/login` - User login
- `POST /auth/register` - New user registration
- `POST /auth/refresh-token` - Refresh access token
- `POST /auth/logout` - User logout
- `GET /auth/me` - Current user profile

#### Clients
- `GET /clients` - List all clients
- `POST /clients` - Create new client
- `GET /clients/{id}` - Get client details
- `PUT /clients/{id}` - Update client
- `DELETE /clients/{id}` - Delete client
- `GET /clients/{id}/financial-summary` - Client financial summary

#### Projects
- `GET /projects` - List projects
- `POST /projects` - Create project
- `GET /projects/{id}` - Get project details
- `PUT /projects/{id}` - Update project
- `PATCH /projects/{id}/status` - Update project status
- `GET /projects/upcoming-deadlines` - Get projects with upcoming deadlines

#### Subscriptions
- `GET /subscriptions` - List subscriptions
- `POST /subscriptions` - Create subscription
- `GET /subscriptions/expiring` - Get expiring subscriptions
- `POST /subscriptions/{id}/renew` - Renew subscription
- `GET /subscriptions/domains` - Get domain subscriptions

#### Invoices
- `GET /invoices` - List invoices
- `POST /invoices` - Create invoice
- `GET /invoices/overdue` - Get overdue invoices
- `POST /invoices/{id}/payments` - Add payment
- `POST /invoices/generate-number` - Generate invoice number

#### Dashboard
- `GET /dashboard/summary` - Get dashboard summary
- `GET /dashboard/revenue-chart` - Get revenue chart data
- `GET /dashboard/expiring-items` - Get expiring items

#### Notifications
- `GET /notifications` - Get user notifications
- `PATCH /notifications/{id}/read` - Mark as read
- `GET /notifications/unread-count` - Get unread count

## 🔒 Security

### Authentication Flow
1. User logs in with email/password
2. Server validates credentials and returns JWT access token + refresh token
3. Client includes access token in `Authorization: Bearer <token>` header
4. Access token expires after 24 hours
5. Refresh token used to obtain new access token
6. Refresh tokens are stored in database and can be revoked

### Data Encryption
- Passwords are hashed using BCrypt
- Sensitive data (login credentials) encrypted using AES/GCM
- Encryption keys stored in environment variables

## 🗄️ Database Schema

### Core Tables
- `users` - System users
- `clients` - Client information
- `projects` - Project details
- `subscriptions` - Subscription tracking
- `invoices` - Invoice records
- `invoice_items` - Invoice line items
- `payments` - Payment records
- `project_milestones` - Project milestones
- `notifications` - User notifications
- `refresh_tokens` - JWT refresh tokens
- `audit_logs` - Audit trail

## 📦 Building for Production

```bash
# Build JAR
mvn clean package

# Build with Docker
docker build -t quiipi-backend .
docker run -p 8080:8080 quiipi-backend
```

## 🐳 Docker Support

```dockerfile
FROM openjdk:17-jdk-slim
COPY target/quiipi-backend-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 🔍 Monitoring

Spring Boot Actuator endpoints available at `/actuator`:
- `/actuator/health` - Application health
- `/actuator/info` - Application info
- `/actuator/metrics` - Application metrics

## 📄 License

Private License - All rights reserved

## 👨‍💻 Author

Built with ❤️ by jjenus