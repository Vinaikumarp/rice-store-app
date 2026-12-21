# Rice Store

Java web app: sign up, log in, pick rice bags, cart, checkout, payment, order history.

- **Frontend:** Spring Boot + Thymeleaf (server-rendered pages written in Java/HTML)
- **Backend:** Spring Boot services + **Amazon DynamoDB** (AWS SDK v2 Enhanced Client)
- **Payment:** mock gateway behind a `PaymentService` interface (swap in Razorpay/Stripe later)

## Run locally

Requirements: JDK 17+, Maven, Docker (for DynamoDB Local).

```bash
docker compose up -d          # DynamoDB Local on :8000
mvn spring-boot:run           # app on http://localhost:8080
```

Tables are created and the rice catalogue is seeded automatically on first start.
Open http://localhost:8080 -> Sign up -> pick bags -> Cart -> Checkout.

Test card: `4242 4242 4242 4242`, expiry `12/29`, CVV `123`. A card ending `0002` is declined.

## Use real AWS DynamoDB

1. In `application.properties` delete the `aws.dynamodb.endpoint` line and set `aws.region`.
2. Provide credentials (env vars, `~/.aws/credentials`, or an IAM role) with
   `dynamodb:CreateTable, DescribeTable, GetItem, PutItem, Query, Scan` on the three tables.
   In production create the tables yourself (IaC) and drop the auto-create call.

## DynamoDB tables

| Table | Key | Stores |
|---|---|---|
| `RiceStore_Users` | PK `email` | name, bcrypt `passwordHash`, createdAt |
| `RiceStore_RiceBags` | PK `id` | name, description, weightKg, price |
| `RiceStore_Orders` | PK `userEmail`, SK `orderId` | status, total, address, transactionId, `items[]` (snapshot of name/price/qty) |

Orders are keyed by user, so "my purchased items" is a single Query and a user can never read someone else's order.

## Layout

```
web/         controllers + login interceptor
service/     AuthService, CartService (per session), CheckoutService, PaymentService (+ mock)
repository/  DynamoDB access (users, rice bags, orders)
model/       DynamoDB beans
templates/   Thymeleaf pages
```

## Before going to production

- Replace `MockPaymentService` with a real gateway using its hosted checkout or tokens. Never handle or store raw card numbers yourself.
- Serve over HTTPS, and add CSRF protection (e.g. Spring Security) to the POST forms.
- Add login rate limiting, stock tracking, and email verification as needed.
