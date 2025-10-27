# 🏦 Banking Microservices Project

یک پروژه میکروسرویس بانکی کامل با Spring Boot 3.x و Java 17

## 📋 معماری سیستم

### 🧩 سرویس‌های موجود:
- **Discovery Server** (Port: 8761) - سرور Eureka برای ثبت و کشف سرویس‌ها
- **API Gateway** (Port: 8080) - Gateway مرکزی برای مسیریابی درخواست‌ها
- **Customer Service** (Port: 8081) - مدیریت اطلاعات مشتریان
- **Account Service** (Port: 8082) - مدیریت حساب‌های بانکی
- **Transaction Service** (Port: 8083) - مدیریت تراکنش‌ها
- **Notification Service** (Port: 8084) - سرویس اعلان‌ها

## 🛠️ تکنولوژی‌های استفاده شده

- **زبان برنامه‌نویسی**: Java 17+
- **فریم‌ورک**: Spring Boot 3.x
- **مدیریت وابستگی**: Maven
- **پایگاه داده**: PostgreSQL
- **ORM**: Spring Data JPA
- **ارتباط بین سرویس‌ها**: OpenFeign
- **ثبت سرویس‌ها**: Spring Cloud Netflix Eureka
- **Gateway**: Spring Cloud Gateway
- **مستندسازی**: Springdoc OpenAPI (Swagger)
- **تست**: JUnit 5 + Mockito

## 📁 ساختار پروژه

```
banking-microservices/
├── discovery-server/           # Eureka Server
├── api-gateway/                # Gateway
├── customer-service/           # مدیریت مشتریان
│   ├── entity/
│   ├── repository/
│   ├── service/
│   ├── controller/
│   └── dto/
├── account-service/            # مدیریت حساب‌ها
│   ├── entity/
│   ├── repository/
│   ├── service/
│   ├── controller/
│   └── client/
├── transaction-service/        # تراکنش‌ها
│   ├── entity/
│   ├── repository/
│   ├── service/
│   └── controller/
└── notification-service/       # اعلان‌ها
    ├── entity/
    ├── repository/
    ├── service/
    └── controller
```

## 💾 تنظیم PostgreSQL

### پایگاه داده‌های مورد نیاز:
- `db_customer` - برای Customer Service
- `db_account` - برای Account Service  
- `db_transaction` - برای Transaction Service
- `db_notification` - برای Notification Service

### اسکریپت ایجاد دیتابیس:
```sql
CREATE DATABASE db_customer;
CREATE DATABASE db_account;
CREATE DATABASE db_transaction;
CREATE DATABASE db_notification;

-- کاربر مشترک
CREATE USER postgres WITH PASSWORD '1234';
GRANT ALL PRIVILEGES ON DATABASE db_customer TO postgres;
GRANT ALL PRIVILEGES ON DATABASE db_account TO postgres;
GRANT ALL PRIVILEGES ON DATABASE db_transaction TO postgres;
GRANT ALL PRIVILEGES ON DATABASE db_notification TO postgres;
```

## 🚀 نحوه اجرا

### 1. راه‌اندازی PostgreSQL
```bash
# نصب PostgreSQL (Ubuntu/Debian)
sudo apt update
sudo apt install postgresql postgresql-contrib

# شروع سرویس PostgreSQL
sudo systemctl start postgresql
sudo systemctl enable postgresql

# ورود به PostgreSQL و اجرای اسکریپت‌های بالا
sudo -u postgres psql
```

### 2. کامپایل پروژه
```bash
cd banking-microservices
mvn clean compile
```

### 3. اجرای سرویس‌ها (به ترتیب)

#### ترتیب اجرا (مهم!):
1. **Discovery Server**: `mvn spring-boot:run -pl discovery-server`
2. **API Gateway**: `mvn spring-boot:run -pl api-gateway`
3. **Customer Service**: `mvn spring-boot:run -pl customer-service`
4. **Account Service**: `mvn spring-boot:run -pl account-service`
5. **Transaction Service**: `mvn spring-boot:run -pl transaction-service`
6. **Notification Service**: `mvn spring-boot:run -pl notification-service`

### 4. یا اجرای همزمان همه سرویس‌ها:
```bash
# در دایرکتوری اصلی پروژه
mvn spring-boot:run
```

## 🔧 تست API

### Postman Collection

#### Customer Service APIs:
```bash
# ایجاد مشتری جدید
POST http://localhost:8080/api/customers
{
  "firstName": "علی",
  "lastName": "احمدی",
  "nationalId": "1234567890",
  "email": "ali.ahmadi@example.com",
  "phoneNumber": "+98 912 345 6789"
}

# دریافت تمام مشتریان
GET http://localhost:8080/api/customers

# جستجوی مشتری
GET http://localhost:8080/api/customers/search?searchTerm=علی
```

#### Account Service APIs:
```bash
# ایجاد حساب جدید
POST http://localhost:8080/api/accounts?accountNumber=ACC001&customerId=1&accountType=CHECKING

# واریز وجه
POST http://localhost:8080/api/accounts/1/credit?amount=1000000

# برداشت وجه
POST http://localhost:8080/api/accounts/1/debit?amount=500000

# انتقال وجه
POST http://localhost:8080/api/accounts/transfer?fromAccountNumber=ACC001&toAccountNumber=ACC002&amount=100000
```

#### Transaction Service APIs:
```bash
# دریافت تراکنش‌های یک حساب
GET http://localhost:8080/api/transactions/account/1

# دریافت تراکنش‌ها در بازه زمانی
GET http://localhost:8080/api/transactions/account/1/date-range?startDate=2025-01-01T00:00:00&endDate=2025-12-31T23:59:59
```

#### Notification Service APIs:
```bash
# ارسال اعلان
POST http://localhost:8080/api/notifications?customerId=1&title=حساب جدید&message=حساب شما با موفقیت ایجاد شد&type=SYSTEM

# دریافت اعلان‌های مشتری
GET http://localhost:8080/api/notifications/customer/1

# اعلان‌های خوانده نشده
GET http://localhost:8080/api/notifications/customer/1/unread
```

## 📊 Dashboard و Monitoring

### Eureka Dashboard
- URL: http://localhost:8761
- مشاهده تمام سرویس‌های ثبت شده

### API Gateway
- URL: http://localhost:8080
- مسیریابی به سرویس‌های مختلف

### Swagger Documentation
- Customer Service: http://localhost:8081/swagger-ui.html
- Account Service: http://localhost:8082/swagger-ui.html
- Transaction Service: http://localhost:8083/swagger-ui.html
- Notification Service: http://localhost:8084/swagger-ui.html

### Health Checks
- Customer Service: http://localhost:8081/actuator/health
- Account Service: http://localhost:8082/actuator/health
- Transaction Service: http://localhost:8083/actuator/health
- Notification Service: http://localhost:8084/actuator/health

## 🧪 تست‌ها

### اجرای تست‌های یک سرویس خاص:
```bash
mvn test -pl customer-service
mvn test -pl account-service
```

### اجرای تست‌های تمام سرویس‌ها:
```bash
mvn test
```

### پوشش تست:
```bash
mvn jacoco:report
```

## 🔍 سناریوی نمونه اجرا

1. **ایجاد مشتری جدید**:
   - مشتری جدید از طریق API Gateway یک حساب می‌سازد

2. **بررسی اطلاعات مشتری**:
   - Account Service بررسی می‌کند آیا مشتری در Customer Service وجود دارد

3. **ثبت تراکنش**:
   - تراکنش‌ها در Transaction Service ثبت می‌شوند

4. **ارسال اعلان**:
   - در صورت موفقیت، Notification Service پیام ارسال می‌کند

## 🚨 ویژگی‌های امنیتی

- **Rate Limiting**: محدودیت درخواست‌ها در Gateway
- **Circuit Breaker**: Hystrix برای مقاومت در برابر خطا
- **Health Monitoring**: نظارت بر وضعیت سرویس‌ها
- **API Documentation**: مستندسازی کامل API ها

