# Pet Platform Backend

Java 17 + Spring Boot + MySQL backend for the uni-app pet mini program.

## What Is Included

- Community: posts, post images, likes, favorites, comments, hot comments, my posts.
- Shop: products, product favorites, cart, checkout, buy now, local-style simulated orders.
- Profile: default user profile, profile update, my posts, mixed favorites.
- Pet care: pet profiles, reminders, upcoming reminders.
- Database: Flyway schema plus seed data for 22 posts, 22 products, default user, cart, order, pet and reminders.

## Run

1. Create a MySQL database:

```sql
CREATE DATABASE pet_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Start the app:

```bash
PET_DB_URL='jdbc:mysql://localhost:3306/pet_platform?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai' \
PET_DB_USERNAME=root \
PET_DB_PASSWORD=root \
mvn spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Verify

```bash
mvn test
mvn -Dmaven.test.skip=true package
```

If Maven is not on PATH on this machine, this workspace has been verified with:

```bash
JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home \
/Users/roland/Desktop/apache-maven-3.9.5/bin/mvn -Dmaven.repo.local=/Users/roland/Desktop/appsRoland/pet/.m2/repository test
```

## API Overview

All v1 APIs use the default local demo user `id=1`; there is no login or payment integration yet.

Community:

- `GET /api/posts?category=&keyword=&page=0&size=10`
- `GET /api/posts/{id}`
- `POST /api/posts`
- `PUT /api/posts/{id}`
- `DELETE /api/posts/{id}`
- `POST /api/posts/{id}/like`
- `POST /api/posts/{id}/favorite`
- `GET /api/posts/{id}/comments`
- `GET /api/posts/{id}/comments/hot`
- `POST /api/posts/{id}/comments`
- `DELETE /api/comments/{id}`
- `POST /api/comments/{id}/like`

Shop:

- `GET /api/products?category=&keyword=&page=0&size=10`
- `GET /api/products/{id}`
- `POST /api/products/{id}/favorite`
- `GET /api/cart`
- `POST /api/cart/items`
- `PUT /api/cart/items/{productId}`
- `PUT /api/cart/select-all?selected=true`
- `DELETE /api/cart/items`
- `POST /api/orders/checkout`
- `POST /api/orders/buy-now`
- `GET /api/orders`
- `POST /api/orders/{id}/complete`
- `DELETE /api/orders/{id}`

Profile and pet care:

- `GET /api/profile`
- `PUT /api/profile`
- `GET /api/profile/posts`
- `GET /api/profile/favorites`
- `GET /api/pets`
- `POST /api/pets`
- `PUT /api/pets/{id}`
- `DELETE /api/pets/{id}`
- `GET /api/reminders`
- `GET /api/reminders/upcoming?limit=3`
- `POST /api/reminders`
- `PUT /api/reminders/{id}`
- `POST /api/reminders/{id}/toggle`
- `DELETE /api/reminders/{id}`
