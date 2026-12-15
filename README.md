# ktor-sample

This project was created using the [Ktor Project Generator](https://start.ktor.io).

Here are some useful links to get you started:
 * [Ktor Documentation](https://ktor.io/docs/home.html)
 * [Ktor GitHub page](https://github.com/ktorio/ktor)
 * [Ktor Slack chat](https://app.slack.com/client/T09229ZC6/C0A974TJ9). [Request an invite](https://surveys.jetbrains.com/s3/kotlin-slack-sign-up).


## Features
Here's a list of features included in this project:

| Name | Description |
|------|-------------|
| [Authentication](https://start.ktor.io/p/io.ktor/server-auth) | Provides extension point for handling the Authorization header |
| [Authentication JWT](https://start.ktor.io/p/io.ktor/server-auth-jwt) | Handles JSON Web Token (JWT) bearer authentication scheme |
| [Status Pages](https://start.ktor.io/p/io.ktor/server-status-pages) | Provides exception handling for routes |
| [Content Negotiation](https://start.ktor.io/p/io.ktor/server-content-negotiation) | Provides automatic content conversion according to Content-Type and Accept headers |
| [kotlinx.serialization](https://start.ktor.io/p/io.ktor/server-kotlinx-serialization) | Handles JSON serialization using kotlinx.serialization library |


## Building & Running
To build or run the project, use one of the following tasks:


| Task | Description |
|------|-------------|
| `./gradlew test`    | Run the tests     |
| `./gradlew build`   | Build the project |
| `./gradlew run`     | Run the server    |

If the server starts successfully, you'll see the following output:
```
2024-12-04 14:32:45.584 [main] INFO  Application - Application started in 0.303 seconds.
2024-12-04 14:32:45.682 [main] INFO  Application - Responding at http://0.0.0.0:8080
```

## PostgreSQL demo database

The Android repository contains `database/MedCare-postgresql.sql`, which creates
the schema and fictional demo records. Run it only against a database intended
for demo data; the demo accounts have a publicly known shared password.

Configure the backend using environment variables:

- `MEDCARE_JDBC_URL`: `jdbc:postgresql://<host>:5432/<database>?sslmode=verify-full&sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory`
- `MEDCARE_DB_USER` and `MEDCARE_DB_PASSWORD`: the database credentials.
- `MEDCARE_JWT_SECRET`: a unique, unpredictable secret; the development
  fallback must not be used on a public server.
- `MEDCARE_HOST` and `PORT`: the interface and port to bind. The Docker image
  sets `MEDCARE_HOST=0.0.0.0` and uses the hosting provider's `PORT`.

Never put credentials in the repository or use real patient data for the demo.
The host's free tier may sleep and delay requests.

For PostgreSQL integration tests, seed a disposable PostgreSQL database with
the script, set `MEDCARE_TEST_POSTGRES_URL`, `MEDCARE_TEST_POSTGRES_USER`, and
`MEDCARE_TEST_POSTGRES_PASSWORD`, and run `./gradlew test`. These tests create
data in that database and are skipped when the variables are not set.

## AI assistant

The authenticated patient endpoint `POST /ai/chat` forwards up to 20 recent
chat turns to an OpenAI-compatible chat-completions API. Configure the backend
environment with:

- `MEDCARE_AI_API_KEY`: provider API key.
- `MEDCARE_AI_MODEL`: model name enabled for that key.
- `MEDCARE_AI_API_URL`: optional full chat-completions URL; defaults to
  `https://api.openai.com/v1/chat/completions`.

Keep the API key only in the backend's secret environment configuration. Chat
messages are sent to the configured provider and are not saved to MedCare's
database. The assistant is for general health information, not diagnosis or
treatment.
