# School Supply Store

Spring Boot microservices project (Software Engineering 2).

## Services

| Service | Port | Swagger |
|---|---|---|
| eureka-server | 8761 | - |
| api-gateway | 8080 | - |
| user-service | 8081 | http://localhost:8081/swagger-ui.html |
| product-service | 8082 | http://localhost:8082/swagger-ui.html |
| purchase-service | 8084 | http://localhost:8084/swagger-ui.html |

Eureka dashboard: http://localhost:8761

## Run

```
docker compose up --build
```

Default admin: `admin@schoolstore.com` / `admin12345`

## Docs

- `docs/User-Purchase-Services-Guide.pdf` - user and purchase services explained
- `docs/postman/` - Postman collection (base url = gateway, port 8080)
