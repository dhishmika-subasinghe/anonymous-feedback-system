# Group E — System design notes

## Main architecture

The application uses Spring Boot controllers for web requests, services for business rules, domain classes for validated project data, and repository interfaces for storage. JDBC repository classes use the configured H2 database. Thymeleaf renders the pages. Questions use a factory to create the correct question subtype, session close events use listeners, and analysis uses a strategy interface so each question type can be analysed by its own class.

## End-to-end workflow

### Use cases

| Actor | Main use cases |
|---|---|
| Administrator | Sign in, manage master data/questions, schedule sessions, create access-code batches, monitor reports and delivery failures |
| Student | Open a session link, submit answers once, see confirmation |
| Dean | Review a pending PDF, approve it, or reject it with a note |
| LIC | Receive the approved report by email |

### Class relationships

```mermaid
classDiagram
    Question <|-- RatingQuestion
    Question <|-- MultipleChoiceQuestion
    Question <|-- TextQuestion
    SessionClosedListener <|.. AnalysisService
    SessionScheduler --> SessionClosedListener : notifies
    AnalysisService --> QuestionAnalysisStrategy : selects
    QuestionAnalysisStrategy <|.. RatingAnalysis
    QuestionAnalysisStrategy <|.. MultipleChoiceAnalysis
    QuestionAnalysisStrategy <|.. TextAnalysis
    AnalysisService --> ReportPreparationService
    ReportPreparationService --> PdfReportGenerator
    ApprovalService --> ReportRepository
    ReportDeliveryService --> NotificationService
    NotificationService <|.. EmailService
```

```mermaid
sequenceDiagram
    actor Admin
    actor Student
    participant Scheduler
    participant Analysis
    participant PDF
    actor Dean
    participant Mail
    Admin->>Scheduler: schedule session and questions
    Admin->>Student: distribute link/QR and one-use code
    Student->>Scheduler: submit validated answers
    Scheduler->>Analysis: session closed event
    Analysis->>PDF: if response minimum is met
    PDF->>Dean: pending aggregate report
    Dean->>PDF: approve or reject with reason
    PDF->>Mail: send only after approval
```

`SessionScheduler` calls registered `SessionClosedListener`s. `AnalysisService` aggregates shuffled anonymous responses and delegates question types to strategy objects. `ReportPreparationService` does nothing below the minimum response count; otherwise it creates the PDF, stores its path in the report record, and queues it for review. `ApprovalService` enforces legal state changes and records audit events. `ReportDeliveryService` checks the approved state before using `NotificationService` (SMTP `EmailService`).

## Anonymity and response storage

### What is stored

- `access_codes` stores a SHA-256 hash, the feedback session, a used flag, and the creation **date**. The original code is shown only when it is generated and is not written to this table.
- `responses` stores a random UUID, the feedback session, and the submission **date** only.
- `answers` stores each answer under the random response UUID and question id.
- `responses` has no student id, access-code hash/id, IP address, user-agent, or precise submission time. Its UUID is random rather than sequential.
- `access_codes` and `responses` are separate tables. Neither contains the other's id or hash, and there is no foreign key between them. Code reads and response reads are shuffled so their database order is not used as a connection.

The common session id groups records for one feedback session; it does not identify which student submitted a particular response. The one-use code is consumed separately from saving the anonymous response. Application code must not log the submitted code or answer text.

### Limits and safeguards

Anonymity is not absolute. A very small response group can make a comment recognizable, and a student can identify themselves in free text. The PDF is withheld below the stricter of the global and per-session response minimum. `CommentAnalyzer` masks common email, phone, student-ID, and introductory-name formats, but cannot reliably find every person's name or indirect clue. A human Dean must review comments before approval. Do not include student-identifying information in test data or use screenshots with real student content.

### Checks

`SchemaPrivacyTest` checks that the response table has a date-only field and contains no identity/code/network columns, and that there is no foreign key from responses to access codes. `AnonymousRepositoryTest` checks that a code can be consumed once and that responses can be stored and loaded without a code lookup key. Tests use synthetic values only.

## Design patterns

- **Factory:** `QuestionFactory` creates the correct question subtype from a type name.
- **Repository:** services depend on repository interfaces; JDBC is an implementation detail.
- **Observer:** session-close listeners receive a close event so analysis can run without coupling it to the scheduler.
- **Strategy:** analysis implementations can vary by question type.
- **Singleton lifecycle:** Spring creates one managed `DatabaseConnection` component and one configured connection pool for the application.

## OOP principles used

- **Encapsulation:** domain state is private and changed through checked methods (questions, sessions, reports).
- **Abstraction:** `Question`, repository interfaces, `NotificationService`, and `SessionClosedListener` describe actions without exposing implementation details.
- **Inheritance:** `RatingQuestion`, `MultipleChoiceQuestion`, and `TextQuestion` extend `Question`; staff roles extend `User`.
- **Polymorphism:** each question subtype validates its own answers and each `QuestionAnalysisStrategy` handles a supported question type.
- **Interfaces:** controllers and services depend on repository, listener, strategy, and notification contracts.
- **Collections:** lists/maps hold session questions, shuffled responses, distributions, section totals, and report insights.

## Main database tables

`users`, `modules`, `lecturers`, `semesters`, `questions`, `question_options`, `feedback_sessions`, `session_questions`, `access_codes`, `responses`, `answers`, `reports`, and `audit_log`. The critical privacy rule is that `responses` and `access_codes` have no relationship to each other. `answers` point only to a random response UUID and a question. Report records contain approval/delivery metadata and a file path, not individual student records.

## Report state model

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> PENDING_APPROVAL: submit
    PENDING_APPROVAL --> APPROVED: Dean approves
    PENDING_APPROVAL --> REJECTED: Dean rejects with reason
    REJECTED --> PENDING_APPROVAL: Administrator resubmits
```

Email delivery has its own `PENDING`, `RETRYING`, `FAILED`, and `SENT` state. The mail service refuses to send unless the report is `APPROVED`.
