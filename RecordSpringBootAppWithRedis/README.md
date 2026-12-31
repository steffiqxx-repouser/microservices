# RecordSpringBootAppWithRedis

Spring Boot 4.2.1 REST application using Redis caching with Java 25.

## Run Redis

```powershell
docker run --name redis -p 6379:6379 -d redis:latest
```

## Run the application

```powershell
.\mvnw.cmd spring-boot:run
```

## API

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/records` | List records |
| GET | `/api/records/{id}` | Get and cache a record |
| POST | `/api/records` | Create a record |
| PUT | `/api/records/{id}` | Update a record |
| DELETE | `/api/records/{id}` | Delete a record |

Example:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/records `
  -ContentType 'application/json' `
  -Body '{"title":"Cached record","description":"Stored by Redis"}'
```
