# 🚚 Relay Freight

A full-stack relay freight logistics platform that intelligently splits long-haul shipments into optimally routed legs, then coordinates real-time bidding, contract generation, and live GPS tracking across drivers.

## Overview

Relay Freight connects **shippers** who need goods transported with **drivers** who pick up individual legs of a journey. When a route exceeds 600 km, the system automatically breaks it into relay segments (~500 km each), opens a 15-minute bid window per leg, scores incoming bids, and issues auto-generated contracts — all with live WebSocket updates.

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3.2, Spring Data JPA, Spring WebSocket (STOMP) |
| Auth | JWT (jjwt 0.11.5), role-based access (SHIPPER / DRIVER / ADMIN) |
| Database | MySQL 8 |
| Cache / TTL | Redis 6 |
| Frontend | React 18, React Router v6, Axios |
| Maps | Leaflet + react-leaflet |
| Real-time | SockJS + STOMP |

## Features

### 🗺️ Relay Routing Algorithm
Routes longer than 600 km are automatically split into legs. The algorithm finds intermediate cities within a geographic corridor (cross-track distance ≤ 200 km), targeting ~500 km per leg, using the Haversine formula and cross-track distance scoring.

### ⏱️ Live Bid Windows
Each leg opens a 15-minute bidding window enforced by a Redis TTL key (`leg:{id}:active`). Drivers near the pickup city (within 500 km) receive a real-time WebSocket notification when a new leg is available.

### 📊 Bid Scoring Engine
When a shipper evaluates bids, a composite score is calculated:
- **Price (35%)** — how competitive the bid is relative to the range
- **Driver Rating (40%)** — average rating of bidding drivers (out of 5)
- **Supply (25%)** — number of bids received (saturation signal)

The engine returns a score out of 10 with a plain-English recommendation (*"Excellent — strong competition, accept now"* / *"Low competition — wait for more bids"*).

### 📄 Auto-Generated Contracts
Accepted bids immediately produce a contract with 5 standard clauses, viewable by both shipper and driver.

### 🗺️ Live Tracker
An animated Leaflet map interpolates truck position along the route at 1×, 10×, or 50× speed playback.

### 🔔 Notifications
In-app notifications for new legs, bid updates, acceptances, and contract events.

### 🎛️ Custom Dashboards & Admin Panel
Shippers and admins can build dashboards from 6 widget types. The admin panel controls platform branding and global settings.

## Project Structure

```
relay-freight/
├── backend/                          # Spring Boot application
│   └── src/main/java/com/relayfreight/
│       ├── auth/                     # JWT auth, User & Driver entities
│       ├── shipment/                 # Shipment, Leg, RelayService, CityCoordinates
│       ├── bid/                      # Bid lifecycle & BidScoringService
│       ├── contract/                 # Contract generation & retrieval
│       ├── tracking/                 # Live position tracking module
│       ├── notification/             # In-app notification system
│       ├── dashboard/                # Dashboard builder & admin panel
│       └── core/                     # Utils (Haversine), Constants, DB config
└── frontend/                         # React SPA
    └── src/
        ├── pages/
        │   ├── Auth.jsx              # Login & Register
        │   ├── Shipper.jsx           # Shipper dashboard & shipment detail
        │   ├── Driver.jsx            # Driver portal & leg bidding
        │   ├── ContractView.jsx      # Contract viewer
        │   ├── LiveTracker.jsx       # Animated map tracker
        │   └── Other.jsx             # Notifications, Settings, Dashboard builder, Admin
        ├── components/Shared.jsx     # Reusable UI components
        ├── context/AuthContext.jsx   # Auth state & JWT management
        └── hooks/useWebSocket.js     # STOMP WebSocket hook
```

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

```properties
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

Then start the server:

```bash
cd backend
mvn spring-boot:run
```

Backend runs on **http://localhost:8080**

### 3. Frontend

```bash
cd frontend
npm install
npm start
```

Frontend runs on **http://localhost:3000** (proxies API calls to port 8080).

## User Roles

| Role | Capabilities |
|---|---|
| **SHIPPER** | Post shipments, view relay legs, evaluate & accept bids, sign contracts, track live location, build custom dashboards |
| **DRIVER** | Browse open legs nearby, place bids, view accepted contracts, update availability & city |
| **ADMIN** | All shipper views + admin panel for branding, global settings, and platform management |

Register at `/register` and select your role. The app redirects to the appropriate dashboard automatically.

## Key Constants

| Constant | Value | Description |
|---|---|---|
| `RELAY_SPLIT_DISTANCE_KM` | 600 km | Minimum route length to trigger relay splitting |
| `LEG_TARGET_KM` | 500 km | Ideal leg length |
| `CORRIDOR_KM` | 200 km | Max cross-track deviation for intermediate cities |
| `BID_WINDOW_MINUTES` | 15 min | How long each leg accepts bids |
| `NEARBY_DRIVER_RADIUS_KM` | 500 km | Radius for notifying available drivers |

## API Overview

| Module | Base Path |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Shipments | `GET/POST /api/shipments` |
| Legs | `GET /api/legs`, `GET /api/legs/{id}` |
| Bids | `POST /api/bids`, `GET /api/bids/leg/{legId}` |
| Contracts | `GET /api/contracts/bid/{bidId}` |
| Tracking | `GET /api/tracking/{shipmentId}` |
| Notifications | `GET /api/notifications` |
| Dashboards | `GET/POST /api/dashboards` |
| Admin | `GET/PUT /api/admin/settings`, `GET/PUT /api/admin/branding` |

WebSocket endpoint: `ws://localhost:8080/ws` — subscribe to `/topic/drivers/{driverId}/legs` for live leg broadcasts.
