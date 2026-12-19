# Group E — Anonymous Student Feedback System

EC2493 Object Oriented Programming semester project - SLIIT Faculty of Engineering.
Students give anonymous module feedback via link/QR; the system analyses it, produces a PDF
report, the Dean approves it, and it is emailed to the Lecturer in Charge.

## Requirements
- Java 17+
- Maven 3.9+

## Build and run
```
mvn clean test
mvn spring-boot:run
```
Open http://localhost:8081

On Windows, use [`run-tidb.bat`](run-tidb.bat) to start the app against the team's TiDB database. The first run asks for TiDB and staff credentials; passwords are stored encrypted for the current Windows account. See [Windows TiDB quick start](docs/quick-start-windows.md).

## Configuration
Business settings live in `src/main/resources/application.properties` (database path,
minimum responses, report folder, comment word lists and retry delay). SMTP and first-run
staff credentials come from environment variables or a private ignored local file. See
`application-example.properties`.

The default database is a persistent local H2 database. To use a MySQL 8 server instead,
see [MySQL setup](docs/mysql-setup.md). Existing H2 records are not copied automatically.

For a local first run, set `FEEDBACK_ADMIN_EMAIL` and `FEEDBACK_ADMIN_PASSWORD` in your
private environment before starting the app. You can optionally set
`FEEDBACK_DEAN_EMAIL` and `FEEDBACK_DEAN_PASSWORD` for a Dean account. Passwords are
hashed before they are stored. The repository contains no default staff passwords.
Use local test-only accounts; do not use these settings for a public deployment.

## Local staff accounts
The application does not contain shared default passwords. To create the first local
Administrator account, set `FEEDBACK_ADMIN_EMAIL` and `FEEDBACK_ADMIN_PASSWORD` in your
private environment, then restart the app. To create a Dean account, also set
`FEEDBACK_DEAN_EMAIL` and `FEEDBACK_DEAN_PASSWORD`. The initializer creates each account
once and stores a salted PBKDF2 hash. Keep these values out of Git and use test-only
accounts for coursework demonstrations.

## Synthetic demo data

The default startup does not seed demo submissions. To create one demo session with 35 synthetic anonymous responses, start the application with `--feedback.demo.seed=true`:

```
mvn spring-boot:run -Dspring-boot.run.arguments=--feedback.demo.seed=true
```

This opt-in mode closes the demo session immediately so the analysis creates an example PDF in the configured report folder and queues it for Dean review. It uses only fictional names and the reserved `example.test` email domain. The generated PDF and local database are runtime artifacts; do not commit them. Demo mode creates new records each time it is enabled, so use a fresh local database when you want a clean demonstration.

For a local presentation only, `FEEDBACK_DEMO_LOGIN_HINT=true` displays the configured
temporary Administrator and Dean sign-in details on the login page.
The values still come from environment variables and are never hard-coded in the project.
Turn this hint off for any public or recorded deployment; the demo login page intentionally
shows passwords when the hint is enabled.

## Documents
See `docs/` and `TASKS.md`.

## AI-use declaration

Generative AI tools (Claude and OpenAI Codex) were used as learning aids on parts of this
project. Assistance included code drafts, test drafts, documentation, and debugging across
the question/session administration, persistence, staff access, anonymous submission,
analysis, PDF report, Dean approval, audit, and email workflow. Codex ran Maven tests and a
local HTTP smoke check. The team must review, adapt, and understand every submitted part,
and each member must update this declaration to accurately state their own use. AI output
is not a substitute for explaining the code in the viva.
