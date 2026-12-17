# Group E — Software requirements summary

## Purpose and boundary

The Anonymous Student Feedback System lets an Administrator configure questions and academic feedback sessions. Students submit answers through a session link or QR code using a one-use code. The app stores answers without student or access-code identifiers, analyses a closed session, withholds reports below the minimum response count, generates a PDF, and requires Dean approval before emailing the Lecturer in Charge (LIC).

This document describes the implemented coursework scope. It does not claim production deployment, external identity verification, or perfect anonymity of free-text comments.

## Main users

- **Administrator:** manage staff-facing setup, questions and sessions; generate access-code batches; monitor reports and email status.
- **Student:** open a feedback link and submit one anonymous response for the selected session.
- **Dean:** review a pending aggregate PDF, approve it, or reject it with a written reason.
- **Lecturer in Charge:** receives the report only after Dean approval.

## Functional requirements

1. Staff sign in with a stored salted password hash; role checks protect Administrator and Dean routes.
2. Administrators manage modules, lecturers, semesters, and reusable questions. Question types are rating (1–5), multiple choice, and free text.
3. An Administrator schedules a feedback session with module, lecturer, semester, open/close times, enrolment, minimum responses, and selected questions. Scheduled sessions can be edited; the scheduler opens and closes sessions and notifies listeners.
4. The system creates one-use access codes and QR images. Code values are not stored in plain form.
5. Students submit answers only while a session is open. Validation happens before a code is consumed. One code cannot submit twice.
6. A response contains answers, session id, and date only. It is not connected to a code or a student identity.
7. On session close, analysis counts rating and multiple-choice answers, analyzes free-text with configured word lists, computes section/overall scores and response rate, and produces summary insights.
8. A report is eligible only if its response count meets both the configured system minimum and the session minimum. Under-threshold sessions do not produce a PDF.
9. Eligible results are written as a PDF with summary, charts, result details, methodology note, and scrubbed comments, then placed in the Dean approval queue.
10. Dean decisions move reports through `DRAFT → PENDING_APPROVAL → APPROVED` or `PENDING_APPROVAL → REJECTED`. A rejection comment is returned to the Administrator.
11. Email delivery is attempted only for an approved report. Status and attempt count are retained; configured retry attempts are scheduled. SMTP secrets are supplied outside Git.

## Quality and privacy requirements

- Java 17+, Spring Boot, Maven, JDBC, H2, Thymeleaf, JUnit 5.
- Keep credentials in environment variables or ignored local configuration.
- Do not store student IDs, code hashes, IP addresses, user agents, or exact submission times with answers.
- Do not publish reports below the configured minimum response count.
- Use synthetic test data only.
- Unit and integration tests cover the service and analysis flows; the latest measured JaCoCo line coverage is recorded in the test plan.
- PDF comment scrubbing catches common email, phone, student-ID, and introductory-name patterns. It cannot reliably detect every name or indirect clue, so human review remains necessary.

## External configuration

Business settings are in `src/main/resources/application.properties`. Staff credentials and SMTP values are read from environment variables; examples are in `application-example.properties`. No shared demo passwords or real SMTP credentials are committed.
