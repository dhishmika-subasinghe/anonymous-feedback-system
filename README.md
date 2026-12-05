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

## Default test accounts
(added in T24)

## Documents
See `docs/` and `TASKS.md`.

## AI-use declaration
(Claude (Anthropic) was used as a learning aid for T27: help designing and writing the Question model, QuestionService, admin pages and tests. I reviewed and ran the code myself.)

OpenAI Codex was used as a learning aid for T28 session scheduling and editing, the session details page, related tests and viva notes, and Javadoc comments for G58 classes. Codex ran the Maven tests. I will review and learn these changes so I can explain them in my viva.
