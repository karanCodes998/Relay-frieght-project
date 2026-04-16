# Relay Freight System

A full-stack relay freight logistics platform built with Spring Boot + React.

## Tech Stack
- **Backend**: Spring Boot 3.2, JPA, WebSocket (STOMP), Redis, JWT, MySQL 8
- **Frontend**: React 18, React Router v6, Axios, Leaflet, SockJS/STOMP

## Prerequisites
- Java 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8
- Redis 6+

## Setup & Run

### 1. Database
```sql
mysql -u root -p
CREATE DATABASE relay_freight;
```

### 2. Backend
Edit `backend/src/main/resources/application.properties`:
```
spring.datasource.password=YOUR_MYSQL_PASSWORD
```
Then run:
```bash
cd backend
mvn spring-boot:run
```
Backend starts on http://localhost:8080

### 3. Frontend
```bash
cd frontend
npm install
npm start
```
Frontend starts on http://localhost:3000

## Default Roles
Register as **SHIPPER** to post shipments and accept bids.
Register as **DRIVER** to bid on legs and manage trips.

## Key Features
- Relay algorithm splits long routes (>600 km) into optimal legs
- 15-minute live bid windows with Redis TTL
- Real-time WebSocket bid updates and notifications
- Auto-generated contracts with 5 standard clauses
- Live truck tracker with animated Leaflet map (1×/10×/50× speed)
- Bid scoring: price (35%) + driver rating (40%) + supply (25%)
- Custom dashboards with 6 widget types
- Admin panel for branding and settings
