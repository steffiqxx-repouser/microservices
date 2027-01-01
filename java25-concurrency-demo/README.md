# Java 25 Concurrency Demo

A database-free Spring Boot 4 application that demonstrates Java 25 concurrency features.

## Run

```powershell
cd D:\workspace\java25-concurrency-demo
mvn spring-boot:run
```

Java 25 preview mode must be enabled by the Maven configuration.

## Endpoints

- `GET /api/concurrency/info`
- `GET /api/concurrency/structured/customer-42`
- `GET /api/concurrency/virtual?count=20`
- `GET /api/concurrency/scoped/acme`

## Demonstrated features

- Spring Boot virtual-thread request handling
- Virtual thread executors
- Java structured concurrency with `StructuredTaskScope`
- `ScopedValue` for request-local immutable values
- `ConcurrentHashMap` and `AtomicInteger`
