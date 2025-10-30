# Stock Market Simulator 🚀

Practice trading Indian stocks in a safe, simulated environment. Register or jump in as a guest, place buy/sell orders with a virtual balance, and watch live prices with lightweight charts — all in a single Spring Boot app that also serves the static frontend.

![Java 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot 3.2](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?logo=springboot&logoColor=white)
![MongoDB](https://img.shields.io/badge/Database-MongoDB-47A248?logo=mongodb&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apache-maven&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-000000?logo=jsonwebtokens&logoColor=white)


## Table of contents
- Features
- Tech stack
- Project structure
- Quick start
- Configuration
- API reference
- Frontend notes
- Security checklist
- Contributing & license

## Features
- ✅ User registration and login (JWT auth)
- 🧪 Guest login for instant try-out
- 💼 Virtual balance with buy/sell trades and running portfolio
- 🔁 Live updating stock list every few seconds
- 📈 Mini sparklines and a portfolio allocation pie chart
- ♻️ Reset simulation (balance + portfolio)
- 📦 Single deploy: API and static frontend in one Spring Boot app

## Tech stack
- Backend: Spring Boot 3.2 (Java 17), Spring Security, MongoDB, JWT
- Frontend: HTML/CSS/JS (Chart.js), served from `src/main/resources/static`

## Project structure
```
.
├─ pom.xml
├─ src/main/java/com/stockmarket
│  ├─ StockMarketApplication.java
│  ├─ config/SecurityConfig.java
│  ├─ controller/*.java
│  ├─ dto/*.java
│  ├─ model/*.java
│  ├─ repository/*.java
│  ├─ security/*.java
│  └─ service/*.java
└─ src/main/resources
   ├─ application.properties
   └─ static/index.html
```

## Quick start
```powershell
# From project root
mvn spring-boot:run

# Or build a runnable JAR
mvn -DskipTests package ; java -jar target/stock-simulator-1.0.0.jar
```
Open the app:
- With context path `/api` (current default): http://localhost:8080/api/
- Without context path: http://localhost:8080/

## Configuration
Edit `src/main/resources/application.properties` as needed.

- Server
  - `server.port=8080`
  - `server.servlet.context-path=/api` (see note below)
- JWT
  - `jwt.secret=change-me-to-a-strong-secret` (use a 256‑bit secret in production)
  - `jwt.expiration=86400000`
- CORS
  - `cors.allowed-origins=http://localhost:3000,http://localhost:4200`
- App
  - `app.initial.balance=100000`
- MongoDB
  - `spring.data.mongodb.uri=...` (set your connection string)

Note: With `server.servlet.context-path=/api`, everything (API + static files) is served under `/api`.
- Frontend entry: http://localhost:8080/api/index.html
- APIs are at: http://localhost:8080/api/**

If you remove the context path, the app serves at root `/` (e.g., http://localhost:8080/index.html) and the API at `/`.

## API reference
All paths below are relative to your context path (e.g., `/api`).

Auth
- POST `/auth/register` → 201 Created
  - Body: `{ "username": "john", "password": "secret" }`
- POST `/auth/login` → 200 OK with token
  - Body: `{ "username": "john", "password": "secret" }`
- POST `/auth/guest` → 200 OK with token (guest user)
- GET `/auth/validate` → Validate token
  - Header: `Authorization: Bearer <token>`

Stocks
- GET `/stocks` → list of stocks with price and history
- GET `/stocks/{symbol}` → stock details

Trade (JWT required)
- POST `/trade/execute` → execute order, returns portfolio + balance
  - Body: `{ "symbol": "TCS", "type": "buy" | "sell", "quantity": 10 }`
- GET `/trade/portfolio` → current portfolio
- GET `/trade/history` → transactions
- POST `/trade/reset` → reset balance and portfolio

## Frontend notes
- The frontend lives in `src/main/resources/static/index.html` and auto-detects the context path.
- It uses relative API calls, so deployment behind reverse proxies works without extra CORS changes.

## Security checklist
- Change `jwt.secret` to a strong secret and keep it out of source control
- Create dedicated DB users and restrict network access to MongoDB
- Enable HTTPS in production (app or reverse proxy)
- Consider rate limiting and basic bot protection on auth endpoints
- Add logging/monitoring (structured logs, metrics)

## Contributing & license
Pull requests are welcome. If you plan to open‑source, add a proper LICENSE file.
This project is provided as‑is.
