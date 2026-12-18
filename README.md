# BankFlow - Java Full Stack Banking Dashboard

An original, educational fintech web application built with **Java 17, Spring Boot, Spring Data JPA, H2 SQL, HTML, CSS, and vanilla JavaScript**. Designed as a hands-on project for Java graduate-trainee preparation.

## Features
- Create named demo bank accounts
- Deposit and withdraw funds with amount validation
- Transfer funds between accounts in a database transaction
- View account balances, recent ledger entries and account-level history
- Dashboard summary and responsive frontend
- REST APIs with JSON requests and consistent error responses
- JUnit 5 integration tests for deposit, transfer and insufficient-funds handling

## Tech stack
Java 17; Spring Boot 3.3.5; Spring Web; Spring Data JPA; Bean Validation; H2 relational database; HTML/CSS/JavaScript; Maven.

## Run locally
Prerequisites: JDK 17+ and Apache Maven 3.9+.

1. Clone the repository.
2. Run: mvn spring-boot:run
3. Open: http://localhost:8080
4. Execute tests: mvn test

The H2 database is in-memory; data resets when the application restarts.

## REST API
- GET /api/health
- GET /api/accounts
- POST /api/accounts with {"owner":"Alex"}
- POST /api/accounts/{id}/deposit with {"amount":500.00}
- POST /api/accounts/{id}/withdraw with {"amount":100.00}
- POST /api/transfers with {"fromAccountId":1,"toAccountId":2,"amount":50.00}
- GET /api/accounts/{id}/transactions
- GET /api/transactions
- GET /api/summary

## Architecture
Controller -> Service (transactional banking rules) -> Spring Data JPA repositories -> H2 SQL.
The browser frontend calls the same REST endpoints using fetch.

## Interview discussion points
OOP (entities/services), Java collections and sorting (sorted account lists), exception handling (invalid amounts, missing accounts, insufficient funds), SQL/JPA persistence, atomic transfer transactions, REST API design and validation.

## Important limitations
This is a **learning/demo application**, not a real banking system. It has no login, account ownership or production security controls. Use demo data only. Real financial software requires authentication, authorization, audit controls, concurrency design and substantial security review.

## Attribution
Original demonstration project prepared with AI assistance as a Java full-stack learning exercise for Prashant Powar. Review and understand the code before representing it as independently implemented or production deployed.

This copy is shared with Dhairyasheel Patil for educational practice and further development, with permission from Prashant Powar.
Original source: https://github.com/Prashantpowar45/open-source-
