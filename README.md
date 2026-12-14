# Anonymous Student Feedback System

EC2943 Object Oriented Programming semester project - SLIIT Faculty of Engineering.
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

## Configuration
Edit `src/main/resources/application.properties` (database path, minimum responses).
SMTP credentials go in `application-local.properties` (git-ignored, never commit).
See `application-example.properties`.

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

## Documents
See `docs/` and `TASKS.md`.

## AI-use declaration
(Claude (Anthropic) was used as a learning aid for T27: help designing and writing the Question model, QuestionService, admin pages and tests. I reviewed and ran the code myself.)

OpenAI Codex was used as a learning aid for T28 session scheduling and editing, the session details page, related tests and viva notes, and Javadoc comments for G58 classes. Codex also assisted with T06–T24 domain, repository, database, and staff login drafts and their tests. Codex ran Maven tests. Group members must review, adapt, understand, and declare the specific assistance they used before submitting their work.
