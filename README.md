# Geo-Spatial Roadside Bike Assistance Backend (Version 1)

A location-based emergency roadside assistance REST API built with **Java** and **Spring Boot**, designed to connect stranded bike riders with nearby available mechanics in real time.

## Key Engineering Features
- **Haversine Geospatial Distance Matching:** Calculates real-world great-circle distance (in km) between a rider's GPS coordinates and registered mechanics, sorting matches from nearest to farthest.
- **Progressive Radius Expansion (Highway Fallback):** Automatically expands the search radius across **5 km -> 15 km -> 30 km** tiers if no mechanics are immediately available nearby.
- **Type-Safe Issue Categorization:** Uses Java Enums (`TYRE`, `ENGINE`, `HEADLIGHTS_INDICATOR`, `CHAIN`, `OIL`, `MISCELLANEOUS`, `ALL`) to ensure strict matching between rider breakdown types and mechanic specialties.
- **Transactional Job Lifecycle:** Manages the complete request state flow (`PENDING -> ACCEPTED -> COMPLETED`), locking mechanic availability on acceptance to prevent double-booking and releasing them upon job completion.

## Tech Stack
- **Language:** Java 27
- **Framework:** Spring Boot 4.x (Spring Web, Spring Data JPA, Hibernate)
- **Database:** H2 In-Memory Database
- **Build Tool:** Maven

## REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/mechanics` | Register a new mechanic with GPS coordinates & specialty |
| `GET` | `/api/mechanics` | List all registered mechanics and their live availability |
| `POST` | `/api/requests` | Submit an emergency breakdown request & fetch nearby mechanics |
| `GET` | `/api/requests` | View all service requests and their statuses |
| `PUT` | `/api/requests/{id}/accept?mechanicId={id}` | Assign a mechanic to a request & lock availability |
| `PUT` | `/api/requests/{id}/complete` | Mark repair as completed & unlock mechanic availability |
