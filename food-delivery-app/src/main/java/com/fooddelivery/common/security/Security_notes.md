# Backend Security Notes (Keep as Code Comments)

> Purpose: These notes explain **why** certain security decisions are made.
> You can copy-paste sections as comments into your code (SecurityConfig, JWT filter, etc.).

---

## 1) Authentication vs Authorization

```java
// Authentication (AuthN): Verifies WHO the user is (login, token validation)
// Authorization  (AuthZ): Verifies WHAT the authenticated user can do (roles/permissions)
// Example: Login = Authentication, Access /admin API = Authorization
```

---

## 2) Why JWT over Sessions (Stateful vs Stateless)

```java
// Sessions are STATEFUL:
// - Server stores user state (sessionId -> user data) in memory/DB/Redis
// - Each request needs a session lookup
// - Hard to scale across multiple servers (Server A has session, Server B doesn't)

// JWT is STATELESS:
// - Server does NOT store user state
// - Token contains userId, roles, expiry, and a signature
// - Any server can validate the token using the same secret/public key
// - Scales well for microservices and horizontal scaling
```

---

## 3) Access Token vs Refresh Token (Why both?)

```java
// Access Token (JWT):
// - Short-lived (5–15 minutes)
// - Used on every API call
// - Limits damage if token is stolen

// Refresh Token:
// - Long-lived (days/weeks)
// - Stored in DB (stateful by design)
// - Used ONLY to get a new access token
// - Can be revoked on logout or compromise

// Flow:
// 1) Login -> Access Token + Refresh Token
// 2) Access Token expires
// 3) Client sends Refresh Token
// 4) Server validates it from DB and issues a new Access Token
```

---

## 4) Why Short-Lived Access Tokens

```java
// Short-lived tokens reduce security risk:
// - If stolen, attacker has a very small usage window
// - This is called reducing the "blast radius"
// - Refresh token allows seamless re-auth without forcing re-login
```

---

## 5) Why Roles are Separate from Users

```java
// Roles are stored separately to allow:
// - Multiple roles per user (e.g., CUSTOMER + RESTAURANT_OWNER)
// - Easy role changes without schema changes
// - Cleaner authorization logic
// - Microservice-friendly design
```

---

## 6) What is @Configuration

```java
// @Configuration tells Spring:
// - This class defines application setup (beans)
// - Methods annotated with @Bean create and configure objects
// - Without @Configuration, Spring ignores the setup
```

---

## 7) What is CSRF and Why It Is Disabled

```java
// CSRF (Cross-Site Request Forgery):
// - Browser-based attack that exploits cookie-based authentication
// - Browser auto-sends cookies to the server

// Why CSRF is disabled here:
// - We use JWT in Authorization headers, NOT cookies
// - Browser does NOT auto-attach JWTs
// - Our API is stateless and safe from CSRF
```

---

## 8) What Does STATELESS Mean in Spring Security

```java
// STATELESS authentication means:
// - Server does not store any user session
// - No HttpSession is created
// - Every request must carry its own authentication (JWT)
// - Improves scalability and reliability
```

---

## 9) What the JWT Filter Does

```java
// JWT Filter responsibilities:
// 1) Intercept incoming HTTP requests
// 2) Extract JWT from Authorization header
// 3) Validate token signature and expiry
// 4) Create Authentication object (user + roles)
// 5) Store Authentication in SecurityContext
// 6) Let Spring Security handle authorization
```

---

## 10) Why Filters Are Used for JWT

```java
// Filters run BEFORE controllers:
// - Central place for security logic
// - No JWT parsing inside controllers
// - Works for all endpoints consistently
```

---

## 11) Interview-Ready One-Liners

```java
// JWT over Sessions:
// "JWT is stateless and scales better in distributed systems compared to server-side sessions."

// CSRF disabled:
// "Our API uses JWT-based authentication instead of cookies, so CSRF protection is not required."

// Stateless auth:
// "Stateless authentication avoids server-side session storage and enables horizontal scaling."
```

