# Ping API

A minimal REST API built with Spring Boot 2.7.18 and Java 8.

## Run

```bash
mvn spring-boot:run
```

## Endpoints

The ping endpoint remains available for health checks:

```bash
curl http://localhost:8080/ping
```

It returns `pong`.

Ask Gemini a question using `GET /ask?q=<prompt>`. For example:

```bash
curl --get --data-urlencode "q=Explain what a REST API is" http://localhost:8080/ask
```

Set `GEMINI_API_KEY` in the application environment before calling `/ask`. The optional `GEMINI_MODEL` environment variable overrides the default model, `gemini-2.5-flash`.

For Render deployment, add `GEMINI_API_KEY` (and optionally `GEMINI_MODEL`) in the service's **Environment** settings. Never put API keys in source code or commit them to the repository.

## Docker Deployment

Build and run the container:

```bash
docker build -t ping-api .
docker run --rm -p 8080:8080 -e GEMINI_API_KEY="$GEMINI_API_KEY" ping-api
```

The Docker image uses the platform-provided `PORT` environment variable and defaults to port `8080`. Verify the ping endpoint with:

```bash
curl http://localhost:8080/ping
```

To test the Gemini endpoint, set a valid `GEMINI_API_KEY` in the container environment and call `/ask` with a URL-encoded `q` parameter.
