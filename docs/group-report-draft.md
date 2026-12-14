# Anonymous Student Feedback System — Group Report Draft

**Course:** EC2493 Object Oriented Programming
**Company:** E · **Main group:** E1  
**Repository:** `dhishmika-subasinghe/anonymous-feedback-system`  
**Status:** Draft for all members to review. This is not a signed contribution statement.

## 1. Abstract

The Anonymous Student Feedback System lets students submit feedback about a module through a one-use link or QR code. Staff schedule the feedback window and select questions. After the session closes, the application aggregates eligible responses, prepares a PDF report, and places it in a Dean review queue. An approved report can then be emailed to the Lecturer in Charge (LIC).

The project focuses on object-oriented design, persistence through repository interfaces, automated tests, and reducing the chance that stored feedback can be linked to a student. It is a local coursework application, not a production deployment.

## 2. Problem and objectives

Paper or informal feedback collection can make it difficult to keep responses anonymous, compare results consistently, and deliver a reviewed summary to the LIC. The system aims to:

- provide a reusable question bank and scheduled sessions;
- accept validated feedback without student accounts;
- separate one-use access-code storage from anonymous response storage;
- summarize ratings and comments only when the minimum response count is met;
- create a report for human review before any email delivery; and
- keep staff actions auditable without copying student content into the audit log.

## 3. Users and scope

**Administrator:** maintains modules, lecturers, semesters, questions, and sessions; generates access codes; checks reports and delivery status.  
**Student:** submits a response through a session link/QR and one-use code; does not sign in or provide a name in the feedback flow.  
**Dean:** reviews a pending report and approves it or rejects it with a reason.  
**LIC:** receives an approved report by email when SMTP is configured.

The implemented scope covers the local web application from staff sign-in through anonymous submission, analysis, PDF creation, Dean approval, and delivery status. Live course data, production deployment, and a real SMTP service are outside this local demonstration.

## 4. Requirements summary

### Functional

1. Staff sign-in with Administrator and Dean roles.
2. Create and maintain module, lecturer, semester, and question records.
3. Schedule and edit eligible sessions, select active questions, and close sessions manually or by schedule.
4. Generate batches of single-use access codes and QR/link packs.
5. Accept rating (1–5), multiple-choice, and free-text answers with validation and a confirmation page.
6. Analyze ratings, response rate, section scores, and anonymized comment themes.
7. Withhold reports below the configured response threshold.
8. Generate a PDF, send it to the Dean review queue, and record approval/rejection.
9. Attempt email delivery only for an approved report and record delivery status.

### Non-functional

- Java 17+, Maven, Spring Boot, Thymeleaf, JDBC, and H2 for the local setup.
- Keep credentials and SMTP secrets outside the repository.
- Store no student name/account, access-code link, IP address, or user-agent in a response record.
- Keep minimum response count and other business settings configurable.
- Test service and analysis code with at least 60% line coverage.

## 5. Architecture and data flow

The application uses a layered structure. Thymeleaf controllers handle web requests; services enforce rules; repository interfaces isolate JDBC persistence; domain classes represent users, questions, sessions, responses, and reports. Analysis and PDF generation consume aggregate response data. The session scheduler notifies analysis listeners when a session closes. Approval happens before the email delivery service can send.

**Main flow:** Administrator schedules session → students submit using one-use codes → code is consumed separately from response persistence → session closes → responses are analyzed → threshold check either withholds or prepares a PDF → Dean approves/rejects → approved PDF is eligible for email delivery.

## 6. Object-oriented design and patterns

- **Encapsulation:** domain objects protect fields through private state and validated methods.
- **Abstraction and inheritance:** abstract `User` and `Question` types share common behavior with role- and question-specific subclasses.
- **Polymorphism:** question-analysis strategies process different question types through a shared contract.
- **Interfaces:** repository, report-generator, notification, and session-close contracts separate policy from implementation.
- **Collections:** lists and maps hold selected questions, answers, analysis results, and session records.
- **Factory:** `QuestionFactory` creates the appropriate question subtype from a type selection.
- **Repository:** repository interfaces hide JDBC details from services.
- **Observer:** the scheduler notifies analysis when a session closes.
- **Strategy:** analysis behavior can vary by question type.

## 7. Anonymity and privacy safeguards

Access-code verification/consumption and response storage use separate repository paths. The response contains a session reference, date-only submission date, and answers; it has no student or access-code identifier. Reads randomize response ordering. The audit log stores a staff actor id, time, and fixed action code, not answer text.

These measures reduce direct linkability, but do not prove perfect anonymity. A free-text answer can include a name or identifying detail, and very small groups or distinctive comments can make a person guessable. The configurable response threshold and Dean review are safeguards; people reviewing reports must still use judgment.

## 8. Verification results

The latest local run on 15 December 2026 reported **130 tests, 0 failures, 0 errors**. Service line coverage was **88.6% (334/377)** and analysis coverage was **96.5% (248/257)**. The end-to-end integration test uses six synthetic answers to verify that session closure creates a PDF and places it in the Dean queue. The master-data admin integration test also creates, edits, lists, and deletes synthetic module, lecturer, and semester records. The opt-in demo mode was previously run with 35 synthetic answers and produced a pending-approval PDF. SMTP success is tested with a test double; a real sandbox send has not been verified.

**Update this section after the final test run** and add screenshots from a freshly seeded synthetic local demo. Do not claim a real email was sent unless the group verifies it.

## 9. Limitations and next steps

- Configure and verify a private SMTP sandbox before recording a delivery demonstration.
- Strict Javadoc generation completed with no warnings on 15 December 2026; T57 is complete.
- Review generated comments for indirect identifying details; the word-list scrubber cannot guarantee this.
- Withheld-session alerts are currently held in application memory and reset on restart.
- Rejected reports can be submitted again by the service, but the interface does not provide a complete edit-and-regenerate workflow.
- Complete group review, saved screenshots, demo video, final archive, and `v1.0` release after the group validates the report and demo. The `v0.3` tag is already published.

## 10. Member responsibilities and contribution areas

The contribution areas below follow the member allocations listed in Worksheet B. They describe each member's assigned area for the group project. The group should adjust an entry if its actual work distribution differed. Do not list AI-generated work as an individual's unaided implementation.

| Member (as listed in Worksheet B) | Contribution area listed in the worksheet |
|---|---|
| Vithanage S. C. P. (G55) | SRS, planning, sprint board/reports |
| Malinda M. G. B. (G55) | Standard form, sample data generator, README/acceptance criteria |
| Mihiranga Y. A. S. T. (G57) | Domain model and design patterns |
| Thavavasan T. (G57) | Architecture/UML, user hierarchy, exceptions, interfaces, design |
| Kumara W. A. H. C. (G58) | Modules/lecturers/semesters services and admin pages |
| Subasinghe P. K. K. D. (G58) | Question/session services, scheduler, admin pages |
| Rajapaksha R. S. M. (G68) | Student feedback form UI |
| Senavirathna K. M. C. S. (G68) | Validation, access codes, QR generator |
| Kumara H. T. P. U. (G70) | Database schema and JDBC repositories |
| Ashini B. H. P. (G70, E1 leader) | Anonymous storage, response service, anonymity tests, coordination |
| Liyanagunawardana R. M. (G59) | Rating statistics and analysis strategy |
| Hettipola R. H. W. M. M. T. (G59) | Scores, response rate, analysis on close |
| Weerakoon S. G. (G62) | Comment analysis and anonymized comment summary |
| Wickramasinghe D. H. H. (G62) | Strengths, improvements, response threshold |
| Jayakody J. A. R. B. (G63, E2 leader) | PDF report and E2 coordination |
| Ranaweera R. A. G. Y. R. (G63) | Charts and report storage |
| Herath H. M. S. M. B. (G66) | Dean login and review portal |
| Ariyarathna I. W. W. M. M. (G66) | Approval workflow and audit |
| Subasingha S. M. E. (G78) | Email delivery and retry workflow |
| Deshan G. C. (G78) | Integration tests, test plan, user manual |

The supplied group roster and Worksheet B contain spelling/ID inconsistencies (including the G57/G78 entries). Check names and IDs against the official student registration list before submission.

## 11. AI-use declaration — group review required

Generative AI tools, including OpenAI Codex and Claude, assisted with code drafts, tests, documentation, debugging, and integration across multiple parts of this application. AI assistance included changes across the full workflow, not only the original G58 assignment. The group must review the Git history and this statement, identify each member's actual use, remove inaccurate claims, and ensure every member can explain the code they submit. AI use must be disclosed according to the project brief.

## 12. Submission checklist

- [ ] Verify every name/ID and confirm that the listed contribution areas still match the group's work; review personal AI-use disclosure.
- [ ] Update test count and coverage from a final clean test run.
- [ ] Add verified synthetic screenshots to the manual and report.
- [ ] Record the demo using `docs/demo-script.md`; keep it under 10 minutes.
- [ ] Configure a Mailtrap sandbox if demonstrating email; never commit credentials.
- [ ] Review/merge the pull request as a group, create the required release tags, and build the final ZIP.
