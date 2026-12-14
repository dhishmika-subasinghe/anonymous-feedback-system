# System design notes

## Main architecture

The application uses Spring Boot controllers for web requests, services for business rules, domain classes for validated project data, and repository interfaces for storage. JDBC repository classes use the configured H2 database. Thymeleaf renders the pages. Questions use a factory to create the correct question subtype, session close events use listeners, and analysis uses a strategy interface so each question type can be analysed by its own class.

## Anonymity and response storage

### What is stored

- `access_codes` stores a SHA-256 hash, the feedback session, a used flag, and the creation **date**. The original code is shown only when it is generated and is not written to this table.
- `responses` stores a random UUID, the feedback session, and the submission **date** only.
- `answers` stores each answer under the random response UUID and question id.
- `responses` has no student id, access-code hash/id, IP address, user-agent, or precise submission time. Its UUID is random rather than sequential.
- `access_codes` and `responses` are separate tables. Neither contains the other's id or hash, and there is no foreign key between them. Code reads and response reads are shuffled so their database order is not used as a connection.

The common session id groups records for one feedback session; it does not identify which student submitted a particular response. The one-use code is consumed separately from saving the anonymous response. Application code must not log the submitted code or answer text.

### Limits and safeguards

Anonymity is not absolute. A very small response group can make a comment recognizable, and a student can identify themselves in free text. Reports therefore need a configurable minimum response threshold before they are produced. Reports should avoid publishing small-group breakdowns and should include comments only when they do not reveal a person's identity. The minimum-response check and report review workflow are implemented in later project tasks; until those are connected, generated output must be treated as development data and not shared as an anonymous report.

### Checks

`SchemaPrivacyTest` checks that the response table has a date-only field and contains no identity/code/network columns, and that there is no foreign key from responses to access codes. `AnonymousRepositoryTest` checks that a code can be consumed once and that responses can be stored and loaded without a code lookup key. Tests use synthetic values only.

## Design patterns

- **Factory:** `QuestionFactory` creates the correct question subtype from a type name.
- **Repository:** services depend on repository interfaces; JDBC is an implementation detail.
- **Observer:** session-close listeners receive a close event so analysis can run without coupling it to the scheduler.
- **Strategy:** analysis implementations can vary by question type.
- **Singleton lifecycle:** Spring creates one managed `DatabaseConnection` component and one configured connection pool for the application.
