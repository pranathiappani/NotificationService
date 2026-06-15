# OmniChannel Notification Microservice

An enterprise-grade, event-driven notification engine designed to handle the asynchronous fan-out routing of alerts across Email, SMS, and WhatsApp. 

Built with **Java 21**, **Spring Boot**, **Apache Kafka**, and **Docker**, this microservice emphasizes high throughput, eventual consistency, and deep observability using **Prometheus** and **Grafana**.

---

## 🚀 Key Features & Highlights

* **Architected an event-driven microservice** using Spring Boot and Apache Kafka, featuring a dynamic template resolution system to automatically route personalized Email, SMS, and WhatsApp messages via the Twilio API.
* **Containerized the application with Docker** and implemented real-time system monitoring using Prometheus and Grafana dashboards to track performance and message delivery rates.
* **Transactional Reliability**: Mitigated eventual consistency race-conditions by ensuring relational database transactions commit prior to publishing asynchronous Kafka events.

---

## 🛠️ Tech Stack

- **Backend Engine**: Java 21, Spring Boot 3, Spring Data JPA
- **Event Streaming**: Apache Kafka, Apache Zookeeper
- **Database**: MySQL 8.0, Flyway (Database Migrations)
- **Observability**: Micrometer, Prometheus, Grafana
- **3rd Party Integrations**: Twilio API (SMS & WhatsApp), JavaMailSender (SMTP)
- **DevOps**: Docker, Docker Compose

---

## 🏗️ Architecture

1. **API Gateway / Dashboard**: An incoming request is made to the `/api/v1/notifications` endpoint containing user data and desired channels (e.g., Email, SMS, WhatsApp).
2. **Database Persistence**: The notification payloads are generated using dynamic templates (`Apache Commons Text`) and persisted to the MySQL database with a `PENDING` status.
3. **Kafka Producer**: The service publishes a `NotificationEvent` to the `notification-created` Kafka topic.
4. **Kafka Consumer (Fan-Out)**: Dedicated consumers listen to the topic, fetch the pending notification from the database, and route the message to the appropriate strategy (Twilio or SMTP).
5. **Observability**: Metrics (like `notifications.queued`) are continuously scraped by Prometheus and visualized in a real-time Grafana dashboard.

---

## 📸 Screenshots

*(Note: Rename your screenshot files and place them in an `assets` folder to make them visible here!)*

### 1. Dashboard UI
![Notification Engine Dashboard](assets/dashboard.png)

### 2. Live Grafana Metrics
![Grafana Dashboard](assets/grafana.png)

### 3. Email Delivery (Dynamic HTML Template)
![Email Notification](assets/email.png)

### 4. SMS & WhatsApp Delivery (Twilio)
![WhatsApp Notification](assets/whatsapp.png)

---

## ⚙️ How to Run Locally

You can spin up the entire 6-container infrastructure with a single command:

```bash
docker-compose up --build -d
```

### Services Started:
- **Notification API & UI**: `http://localhost:8081`
- **Grafana Dashboard**: `http://localhost:3000` (User: `admin` | Pass: `admin`)
- **Prometheus**: `http://localhost:9090`
- **Kafka Broker**: `localhost:9092`
- **MySQL Database**: `localhost:3310`

### Shutting Down
To gracefully stop all containers and clear the temporary Kafka cache (while preserving your MySQL database data):
```bash
docker-compose down
```
