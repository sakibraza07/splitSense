# SplitSense

A group expense-splitting app, similar to Splitwise. Friends create a group, log shared expenses, see who owes whom, and record settle-up payments.

This repository contains the **backend REST API**. An Android client is in progress.

## Tech stack

- **Java** with **Spring Boot 4**
- **PostgreSQL** with Spring Data JPA / Hibernate
- **Spring Security** with **JWT** authentication
- Bean Validation for request checks

## Features

- Register and log in; every other request needs a JWT token
- Create groups and add or remove members
- Add expenses that split evenly across group members (remainder cents distributed fairly)
- Live balances per group: who is owed and who owes
- Record settle-up payments between members
- Group-level authorization (see below)

## Authorization rules

| Action | Who is allowed |
|---|---|
| View a group, its expenses, balances, payments | Group members only (others get 404) |
| Add an expense | Group members; payer must be a member |
| Rename or delete a group, remove other members | Group owner (creator) only |
| Leave a group | Any member except the owner |
| Delete an expense | The payer or the group owner |
| Record a payment | Only the payer or the receiver |
| Edit or delete a user account | That user only |

The current user is always taken from the JWT, never from the request body, which prevents users from acting on someone else's behalf.

## API overview

All endpoints except `/api/auth/**` require the header `Authorization: Bearer <token>`.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Create an account, returns a token |
| POST | `/api/auth/login` | Log in, returns a token |
| GET | `/api/users/me` | Current user |
| PUT / DELETE | `/api/users/{id}` | Update or delete your own account |
| POST | `/api/groups` | Create a group (you become owner) |
| GET | `/api/groups` | Groups you belong to |
| GET / PUT / DELETE | `/api/groups/{id}` | View, rename, or delete a group |
| POST | `/api/groups/{id}/members` | Add a member |
| DELETE | `/api/groups/{id}/members/{userId}` | Remove a member or leave |
| POST | `/api/expenses` | Add an expense split evenly |
| GET | `/api/expenses/group/{groupId}` | Expenses in a group |
| GET | `/api/expenses/group/{groupId}/balances` | Balances in a group |
| DELETE | `/api/expenses/{id}` | Delete an expense |
| POST | `/api/payments` | Record a settle-up payment |
| GET | `/api/payments/group/{groupId}` | Payments in a group |

## Running locally

**Requirements:** Java 25+, PostgreSQL

1. Create the database:
   ```bash
   createdb splitsense
   ```
2. Set environment variables:
   ```bash
   export JWT_SECRET=$(openssl rand -base64 48)
   export DB_PASSWORD=your_postgres_password   # leave unset if none
   ```
3. Start the app:
   ```bash
   ./mvnw spring-boot:run
   ```
   The API runs on `http://localhost:8080`.

## Example

```bash
# Register and get a token
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Asha","email":"asha@test.com","password":"pass1234"}'

# Create a group
curl -X POST http://localhost:8080/api/groups \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Hostel"}'
```

## Roadmap

- [ ] Android client (Kotlin)
- [ ] Receipt scanning with OCR to auto-fill expenses
- [ ] Unequal splits (by amount or percentage)
- [ ] Deployment