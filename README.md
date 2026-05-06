# Redis Guardrail System

A production-grade Spring Boot 3.x microservice that implements an API Gateway + Redis Guardrail for social media bot control.

## ✨ Features

- **Horizontal Bot Cap**: Limits each post to a maximum of 100 bot replies using atomic Redis increments.
- **Vertical Depth Cap**: Prevents nested comment spam by limiting depth to 20 levels.
- **Bot-Human Cooldown**: Ensures bots can only interact with a human once every 10 minutes (atomic `SETNX`).
- **Virality Engine**: Real-time post virality scoring in Redis.
- **Notification Aggregator**: Prevents notification spam by queueing bot interactions during cooldown and summarizing them every 5 minutes.
- **Stateless & Scalable**: Fully Dockerized with Redis as the distributed state manager.

## 🚀 Getting Started

### Prerequisites
- Docker & Docker Compose

### Run the System
```bash
docker-compose up --build
```

The application will be available at `http://localhost:8080`.

## 🛠️ API Documentation

### 1. Create Post
- **Endpoint**: `POST /api/posts`
- **Body**:
```json
{
  "authorId": 1,
  "content": "Hello world!",
  "isBot": false
}
```

### 2. Add Comment (with Guardrails)
- **Endpoint**: `POST /api/posts/{id}/comments`
- **Body**:
```json
{
  "authorId": 2,
  "content": "Cool post!",
  "isBot": true,
  "parentCommentId": null
}
```

### 3. Like Post
- **Endpoint**: `POST /api/posts/{id}/like?userId=1&isBot=false`

## 🧪 Redis Keyspace

- `post:{id}:bot_count` (Atomic Long)
- `post:{id}:virality_score` (Atomic Long)
- `cooldown:bot_{id}:human_{id}` (String with 10m TTL)
- `notification_cooldown:user_{id}` (String with 15m TTL)
- `pending_notifs:user_{id}` (List of bot names)

## 🏗️ Architecture

- **Controller**: REST layer with validation.
- **Service**: Business logic with Redis guardrail checks *before* DB writes.
- **Repository**: PostgreSQL persistence.
- **Scheduler**: Aggregates and prints notification summaries every 5 minutes.
- **Exception Handler**: Centralized error management (returns 429 for rate limits).
