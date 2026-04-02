# Backend Engineer Test - Microservices Payment System

## 🗄️ Database Setup

### 📌 Payment Service (PostgreSQL)

#### 1. Create Database

```sql
CREATE DATABASE payment_db;
```

---

#### 2. Create Table

```sql
CREATE TABLE payments (
    id SERIAL PRIMARY KEY,
    order_id VARCHAR(50),
    transaction_id VARCHAR(100) UNIQUE,
    amount NUMERIC(15,2),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

#### 3. application.yml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/payment_db
    username: postgres
    password: postgres

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

---

### 📌 Order Service (H2 - In Memory)

#### Tidak perlu create database manual

Table akan otomatis dibuat oleh JPA.

#### application.yml

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:orderdb
    driver-class-name: org.h2.Driver
    username: sa
    password:

  jpa:
    hibernate:
      ddl-auto: create-drop

  h2:
    console:
      enabled: true
```

---


## 📌 Overview

Project ini merupakan implementasi sistem pembayaran berbasis microservices yang terdiri dari:

* Payment Service (Port: 8081)
* Order Service (Port: 8082)
* Notification Service (Port: 8083)

Sistem ini dirancang untuk handle kondisi:

* Callback dari payment gateway bisa terjadi lebih dari 1 kali
* Network timeout sering terjadi
* Tidak boleh terjadi double charge

---

## ⚙️ Setup & Run

### 1. Clone Repository

```bash
git clone https://github.com/imam-ramadani/backend-test.git
cd backend-test
```

### 2. Run Each Service

Jalankan satu per satu:

```bash
cd java-payment-service
mvn spring-boot:run
```

```bash
cd order-service
mvn spring-boot:run
```

```bash
cd notification-service
mvn spring-boot:run
```

---

## 🧪 Testing (Postman)

### 1. Create Order

**POST** `http://localhost:8082/orders`

Body:

```json
{
  "orderId": "ORD-001",
  "amount": 100000
}
```

---

### 2. Process Payment

**POST** `http://localhost:8081/payments/process`

Body:

```json
{
  "orderId": "ORD-001",
  "amount": 100000
}
```

---

### 3. Simulate Payment Gateway Callback

**POST** `http://localhost:8081/payments/callback`

Body:

```json
{
  "orderId": "ORD-001",
  "transactionId": "TXN-123",
  "amount": 100000,
  "status": "SUCCESS"
}
```

---

### 🔁 Test Duplicate Callback (IMPORTANT)

Kirim request callback yang sama 2x:

```json
{
  "orderId": "ORD-001",
  "transactionId": "TXN-123",
  "amount": 100000,
  "status": "SUCCESS"
}
```

Expected:

* Request pertama → sukses simpan
* Request kedua → di-ignore (tidak double charge)

---

### 4. Check Order Status

**GET** `http://localhost:8082/orders/ORD-001`

---

## 🧠 Architecture Notes

### ✅ Idempotency (Prevent Double Charge)

* Menggunakan `transactionId` sebagai unique constraint
* Callback duplicate akan di-ignore

### ✅ Resilience

* Handle network failure dengan try-catch
* External call (order & notification) dibuat toleran terhadap error

---

# 📚 Section 2 - External Service Handling

### a) Kapan retry tidak boleh dilakukan?

* Request tidak idempotent (contoh: payment)
* Error 4xx (client error)
* Retry sudah mencapai limit
* Service external sedang overload

---

### b) Retry vs Circuit Breaker

Retry:

* Mencoba ulang request yang gagal

Circuit Breaker:

* Menghentikan request sementara jika error terlalu sering

---

### c) Risiko retry tanpa backoff

* Thundering herd problem
* Service overload
* Cascading failure

Solusi: gunakan exponential backoff + jitter

---

# 📚 Section 3 - Logging & Tracing

### a) Minimum log info

* timestamp
* level
* service name
* traceId
* requestId
* endpoint
* error message

---

### b) Tracing request

* Gunakan traceId di setiap service
* Propagate via header

---

### c) Dampak traceId tidak konsisten

* Tidak bisa tracking end-to-end
* Debugging sulit
* Root cause sulit ditemukan

---

# 📚 Section 4 - Message Broker

### a) Idempotent consumer

* Simpan eventId
* Cek sebelum proses

---

### b) Ordering

* Kafka menjamin per partition
* Consumer tetap harus handle

---

### c) Dampak jika ordering rusak

* Data inconsistency
* Status bisa salah

---

# 📚 Section 5 - Caching

### a) Cache invalidate

* Saat data berubah
* TTL habis

---

### b) Cache sebagai source of truth?

Tidak. Database tetap source utama.

---

### c) Mencegah cache stampede

* Locking
* Early refresh
* Random TTL

---

# 📚 Section 6 - Security

### a) API key cukup?

Tidak cukup

---

### b) Mencegah service palsu

* mTLS
* Network restriction
* OAuth2

---

### c) Risiko JWT tanpa expiry pendek

* Token bisa disalahgunakan lama
* Tidak bisa revoke cepat

---

## 🚀 Branch

```
development
```

---

## 👨‍💻 Author

GitHub: imam-ramadani
