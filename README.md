# Rice Store (MySQL edition)

Java web app: sign up, log in, pick rice bags, cart, checkout, payment, order history.

- **Frontend:** Spring Boot + Thymeleaf pages
- **Backend:** Spring Boot services + **MySQL** via Spring Data JPA (Hibernate)
- **Payment:** mock gateway behind a `PaymentService` interface (swap in Razorpay/Stripe later)

## Run locally

Requirements: JDK 17+, Maven, Docker (or your own MySQL 8).

```bash
docker compose up -d          # MySQL on :3306 (root / rootpass, database "ricestore")
mvn spring-boot:run           # app on http://localhost:8080
```

Tables are created automatically on first start (`spring.jpa.hibernate.ddl-auto=update`) and the rice
catalogue is seeded. Open http://localhost:8080 -> Sign up -> pick bags -> Cart -> Checkout.

Test card: `4242 4242 4242 4242`, expiry `12/29`, CVV `123`. A card ending `0002` is declined.

### Using your own MySQL

Set environment variables (or edit `application.properties`):

```
DB_URL=jdbc:mysql://<host>:3306/ricestore?useSSL=true&serverTimezone=UTC
DB_USER=<user>
DB_PASSWORD=<password>
```

To create the tables yourself instead, run `sql/schema.sql` and set `spring.jpa.hibernate.ddl-auto=validate`.

## Tables

| Table | Key | Stores |
|---|---|---|
| `users` | `email` | name, bcrypt `password_hash`, created_at |
| `rice_bags` | `id` | name, description, weight_kg, price |
| `orders` | `id` (index on user_email, created_at) | user_email (FK), status, total, shipping_address, transaction_id |
| `order_items` | auto id, `order_id` (FK) | rice_bag_id, name, weight_kg, unit_price, quantity (snapshot at purchase time) |

An order and its items are saved in one transaction, only after payment succeeds.

## Layout

```
web/         controllers + login interceptor
service/     AuthService, CartService (per session), CheckoutService, PaymentService (+ mock)
repository/  Spring Data JPA repositories
model/       JPA entities
templates/   Thymeleaf pages
sql/         reference schema
```

## Before going to production

- Replace `MockPaymentService` with a real gateway using hosted checkout or tokens. Never store raw card numbers.
- Use HTTPS, add CSRF protection (e.g. Spring Security), and use a dedicated MySQL user instead of root.
- Manage schema with SQL scripts or Flyway and set `ddl-auto=validate`.
