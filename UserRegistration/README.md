# UserRegistration

Java 25, Spring Boot 4.2.1, Spring Cloud 2026.0.1. Needs Maven.

| Module | Port |
|---|---|
| authorization-server | 9000 |
| gateway | 8080 |
| resource-server | 8081 |

## Run (from this folder, one terminal each, authorization server first)

    mvn -pl authorization-server spring-boot:run
    mvn -pl resource-server spring-boot:run
    mvn -pl gateway spring-boot:run

## Try it
Open http://localhost:8080/api/users/me and log in as `user` / `password`.
`/api/admin/dashboard` returns 403 for `user`. Use a private window to log in as `admin` / `admin123`.

Demo only: plain-text client secret, hard-coded passwords, HTTP, and signing keys regenerated on each restart.
