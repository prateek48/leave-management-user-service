# Leave Management — user-service

Spring Boot + Kotlin + Netflix DGS subgraph that owns users. It handles `signup` and `login` (BCrypt passwords, HS256 JWTs valid for 1 hour) and serves the `User` entity to the federation gateway. It also runs a gRPC server that leave-service calls to read a user's `totalLeaves`.

| What | Where |
| --- | --- |
| GraphQL subgraph | `http://localhost:8080/graphql` |
| gRPC server (`GetUser`) | `localhost:9091` |

## Prerequisites

- JDK 17 (the Gradle toolchain is pinned to 17 and does not download it)
- A PostgreSQL database (the default config points at Supabase)
- The [user-schema](https://github.com/prateek48/leave-management-user-schema) library published to your local Maven repo:

  ```bash
  # in the user-schema repo
  ./gradlew publishToMavenLocal
  ```

## Configuration

| Variable | Required | Purpose |
| --- | --- | --- |
| `DB_PASSWORD` | yes | Password for the Postgres user in `spring.datasource.url` |
| `JWT_SECRET` | yes, in practice | HMAC key for signing JWTs, at least 32 bytes. **Must be identical in the gateway.** If you leave it unset, a demo key that is checked into the code is used, so never leave it unset outside local development. |
| `SPRING_DATASOURCE_URL` | no | Use a different database instead of the one in `application.properties` |
| `SPRING_DATASOURCE_USERNAME` | no | Database user (default `postgres`) |

Generate a secret once and use the same value here and in the gateway:

```bash
openssl rand -base64 48
```

The `users` table is created automatically on startup (`spring.jpa.hibernate.ddl-auto=update`).

## Run

```bash
export DB_PASSWORD='your-db-password'
export JWT_SECRET='the-same-secret-as-the-gateway'
./gradlew bootRun
```

To run against a local Postgres instead:

```bash
export SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/postgres'
```

## Test

```bash
./gradlew test
```

## Running the whole system

Start the pieces in this order. The gateway reads both subgraph schemas when it starts, so both services must be up before it.

| Order | Repo | Command | Port |
| --- | --- | --- | --- |
| 1 | [user-schema](https://github.com/prateek48/leave-management-user-schema) | `./gradlew publishToMavenLocal` | — |
| 2 | **user-service** (this repo) | `./gradlew bootRun` | 8080, 9091 |
| 3 | [leave-service](https://github.com/prateek48/leave-management-leave-service) | `./gradlew bootRun` | 8081 |
| 4 | [gateway](https://github.com/prateek48/leave-management-gateway) | `npm start` | 4000 |
| 5 | [web](https://github.com/prateek48/leave-management-web) | `npm run dev` | 5173 |

Then open http://localhost:5173/signup.
