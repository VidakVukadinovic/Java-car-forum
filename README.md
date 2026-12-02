# Car Forum – Spring Boot REST API + React

The car forum from my [diploma thesis](https://github.com/VidakVukadinovic/Diplomski-web-forum-cars), with the backend rebuilt in Java and Spring Boot to compare the two stacks.

## Why rebuild it?

The Laravel version worked, so this was a deliberate trade-off study: rebuild the same product on a different stack and compare how each handles security, structure and speed of development. Same users, same features; only the engineering choices change.

## Features

- Registration and login with **JWT authentication** (Spring Security, stateless)
- Role-based access: users and admins; admins manage users and their roles
- Cars, posts (with categories and images), comments and likes
- Image uploads (multipart)
- Consistent JSON error responses through a global exception handler

## Tech stack

| Layer | Tools |
|---|---|
| Backend | Java 17, Spring Boot 3.3, Spring Web, Spring Security, Spring Data JPA (Hibernate), Bean Validation |
| Auth | JWT (jjwt) |
| Database | MySQL |
| Frontend | React 19, React Router, Vite |

## Project structure

```
src/main/java/com/example/carforum/
├── controller/   REST endpoints (auth, cars, posts, comments, likes, uploads, admin users)
├── service/      business logic
├── repository/   Spring Data JPA repositories
├── model/        JPA entities (User, Role, Car, Post, Comment, PostLike, images)
├── dto/          request and response objects with validation
├── security/     JWT filter, token utilities, user details service
├── exception/    global error handling
└── config/       security and web (CORS) configuration
frontend/         React + Vite client
```

## Main endpoints

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me` |
| Posts | `GET /api/posts/public`, `GET/POST/PUT/DELETE /api/posts` |
| Comments | `GET /api/comments/post/{postId}`, `POST/PUT/DELETE /api/comments` |
| Likes | `GET/POST/DELETE /api/posts/{postId}/likes` |
| Cars | `GET/POST/PUT/DELETE /api/cars` |
| Admin | `GET/POST/PUT/DELETE /api/admin/users`, `PUT /api/admin/users/{id}/role` |

## Running locally

Requirements: Java 17, MySQL, Node.js.

```bash
# Backend: create a MySQL database "car_forum", then set the datasource
# username/password and jwt.secret in src/main/resources/application.properties
./mvnw spring-boot:run          # starts on http://localhost:8080

# Frontend
cd frontend
npm install
npm run dev
```
