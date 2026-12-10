# Ping API

A minimal REST API built with Spring Boot 2.7.18 and Java 8.

## Run

```bash
mvn spring-boot:run
```

## Endpoint

```bash
curl http://localhost:8080/ping
```

Returns `pong`.

## Docker Deployment

Build the container image:

```bash
docker build -t ping-api .
```

Run it locally:

```bash
docker run --rm -p 8080:8080 ping-api
```

Verify the endpoint:

```bash
curl http://localhost:8080/ping
```

The response is `pong`. The container uses `${PORT:-8080}` for dynamic cloud-platform port binding and falls back to port `8080` locally.
