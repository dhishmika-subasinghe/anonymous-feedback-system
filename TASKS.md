# Group E — Anonymous Student Feedback System – Structure & Task List

EC2493 Object Oriented Programming · Company E · Deadline: **Fri 18 Dec 2026, 5:00 PM**
Plan written: Mon 30 Nov 2026. Tick a box (`[x]`) in the same commit that finishes the task.

---

## 1. Tech decisions (justify these in the design document)

| Layer | Choice | Why |
|---|---|---|
| Language / build | Java 17+, Maven | Required by brief |
| Web | Spring Boot + Thymeleaf + Bootstrap 5 | Mobile-responsive (360 px), one framework, server-side pages |
| Database | H2 (file mode) or SQLite via **JDBC** | SQL required; behind `Repository<T,ID>` interfaces |
| PDF | OpenPDF (or PDFBox) | Allowed library |
| Charts | JFreeChart (rendered as PNG into the PDF) | Brief names it. Note: Worksheet B says "Rechart" – that is a JavaScript library and will not work inside a Java PDF; use JFreeChart |
| QR code | ZXing | Link/QR access (FR2, FR9) |
| Email | Spring Mail / Jakarta Mail + Mailtrap sandbox | Never commit real credentials |
| Tests | JUnit 5 + Mockito + JaCoCo (≥ 60 % on service + analysis) | NFR Testability |

Statistics, analysis, comment tagging and workflow logic must be **hand-written** (brief, section 7).

---

## 2. Repository structure

```
anonymous-feedback-system/
├── README.md                      build, run, config, default test accounts
├── TASKS.md                       this file
├── pom.xml
├── .gitignore                     target/, *.db, application-local.properties, reports/
├── docs/
│   ├── srs.md                     use cases, user stories, FR/NFR, assumptions
│   ├── design.md                  architecture, UML, schema, patterns, anonymity analysis
│   ├── test-plan.md               test cases, results, coverage
│   ├── user-manual.md             student / admin / dean guides + screenshots
│   ├── uml/                       .puml sources + exported PNGs
│   └── sprints/sprint-1.md …      one page per week
├── src/main/java/com/sliit/feedback/
│   ├── FeedbackApplication.java
│   ├── config/                    ConfigLoader, DatabaseConnection (Singleton), SchemaInitializer
│   ├── domain/
│   │   ├── user/                  User (abstract), Administrator, Dean, LecturerInCharge
│   │   ├── question/              Question (abstract), RatingQuestion, MultipleChoiceQuestion,
│   │   │                          TextQuestion, QuestionFactory
│   │   ├── session/               FeedbackSession, Module, Semester, Lecturer
│   │   ├── response/              Response, Answer (immutable)
│   │   └── report/                Report, ReportStatus, DeliveryStatus, AuditLogEntry
│   ├── exception/                 DuplicateSubmissionException, InvalidAccessCodeException,
│   │                              ValidationException, SessionClosedException,
│   │                              ReportNotApprovedException, EmailDeliveryException,
│   │                              InsufficientResponsesException
│   ├── repository/                Repository<T,ID> + 9 interfaces
│   ├── repository/jdbc/           Jdbc*Repository implementations
│   ├── service/                   ModuleService, LecturerService, QuestionService, SessionService,
│   │                              SessionScheduler, AccessCodeService, QrCodeGenerator,
│   │                              ResponseService, ResponseValidator, AuthService,
│   │                              ApprovalService, AuditLogService
│   ├── analysis/                  AnalysisStrategy, RatingAnalysis, StatisticsCalculator,
│   │                              AnalysisService, CommentAnalyzer, StrengthsFinder,
│   │                              MinResponseChecker
│   ├── report/                    ReportGenerator (interface), PdfReportGenerator,
│   │                              ChartBuilder, ReportStorage
│   ├── notification/              NotificationService (interface), EmailService, RetryPolicy
│   ├── observer/                  SessionClosedListener
│   └── web/                       FeedbackFormController, AdminController, ReviewController,
│                                  LoginController
├── src/main/resources/
│   ├── application.properties     DB path, SMTP host/port, min-response threshold (no secrets)
│   ├── application-example.properties
│   ├── schema.sql
│   ├── templates/                 Thymeleaf pages (student/, admin/, dean/, fragments/)
│   └── static/                    css, js, images
├── src/test/java/…                mirrors main packages
└── scripts/SampleDataGenerator    30+ anonymous responses for one module
```

Design patterns to apply and justify (need ≥ 3): **Factory** (QuestionFactory), **Singleton** (DatabaseConnection), **Observer** (SessionClosedListener → AnalysisService), **Repository**, **Strategy** (AnalysisStrategy), optionally **Template Method** (report sections).

---

## 3. Git workflow (so the history proves daily work)

- Branch per task: `feature/T05-domain-question`, merge to `main` through a pull request. Never commit straight to `main` after Dec 1.
- Small commits, at least one per working day. Message format:
  `feat(domain): add abstract Question and RatingQuestion` · `test(analysis): cover median for even counts` · `docs(srs): add use cases` · `fix(repo): …`
- Use GitHub Issues: one issue per task ID below, close it from the PR (`Closes #12`).
- Tag `v0.1` (Sprint 1), `v0.2` (Sprint 2), `v0.3` (Sprint 3, feature complete) and **`v1.0` before submission**.
- Never commit passwords, SMTP credentials, real student data, `.db` files or generated reports.
- Do not back-date commits or bulk-push at the end; the real history is the evidence.

> **Academic integrity (brief, section 13):** AI tools may only be used as learning aids and must be **declared in the group report**. You must be able to explain every line you submit at the viva. Write and understand your own assigned classes. Keep a short note of what you used AI for.

---

## 4. Task list

Owner tags come from Worksheet B (G55 … G78). Take the ones assigned to you; the rest show what you depend on.

### Phase 0 – Foundation (Nov 30 – Dec 1)
- [x] **T01** Create GitHub repo, README skeleton, `.gitignore`, branch rules · *G55/G70* · `chore: initial repo`
- [x] **T02** Maven `pom.xml` with Spring Boot, Thymeleaf, JDBC, H2, JUnit, JaCoCo; "Hello" page runs · *G70*
- [x] **T03** Create package structure above (empty `package-info.java`) · *G57*
- [x] **T04** `application.properties` + `application-example.properties`, `ConfigLoader` · *G70*
- [x] **T05** GitHub Issues for T01–T60, project board, `docs/sprints/sprint-1.md` · *G55*
- [x] **T06** Enums and exceptions: `ReportStatus`, `DeliveryStatus`, all custom exceptions · *G57*
- [x] **T07** Shared interfaces: `SessionClosedListener`, `AnalysisStrategy`, `ReportGenerator`, `NotificationService` · *G57*

### Phase 1 – Domain model (Dec 2 – 3)
- [x] **T08** Abstract `User` + `Administrator`, `Dean`, `LecturerInCharge` (private fields, validated setters) · *G57*
- [x] **T09** Abstract `Question` + `RatingQuestion` (1–5), `MultipleChoiceQuestion`, `TextQuestion`; mandatory flag, `validate(answer)` · *G57*
- [x] **T10** `QuestionFactory` (Factory pattern) · *G57*
- [x] **T11** `Module`, `Semester`, `Lecturer` (LIC with email), `FeedbackSession` (open/close dates, enrolment, min responses) · *G57*
- [x] **T12** Immutable `Response` / `Answer` (date only, no student/code link) · *G57*
- [x] **T13** `Report`, `AuditLogEntry` · *G57*
- [x] **T14** Unit tests for domain validation · *G57*
- [x] **T15** `StandardFormTemplate`: the SLIIT form v1.3 as a question set (8 lecturer rating items, Yes/No items, 3 module items, 2 free-text boxes, attendance/grade/workload) · *G55*

### Phase 2 – Database & repositories (Dec 2 – 6)
- [x] **T16** `schema.sql`: modules, lecturers, semesters, questions, sessions, session_questions, users, reports, audit_log, delivery_status, **access_codes**, **responses**, **answers** · *G70*
- [x] **T17** `DatabaseConnection` (Singleton) + `SchemaInitializer` · *G70*
- [x] **T18** `Repository<T,ID>` and the 7 interfaces (Module, Lecturer, Question, Session, User, Report, AuditLog) · *G70*
- [x] **T19** Jdbc implementations for those 7 + tests · *G70*
- [x] **T20** `AccessCodeRepository`, `ResponseRepository`: **no foreign key, no shared ID, no ordering link**, date only; shuffle/randomise on read · *G70 (Ashini's part)*
- [x] **T21** Repository tests incl. an anonymity test proving responses cannot be joined to codes · *G70*
- [x] **T22** Anonymity analysis section in `docs/design.md` (small counts, unique comments, insertion order, no IP/user-agent logging) · *G70/G57*

### Phase 3 – Security (Dec 4 & 7)
- [x] **T23** `AuthService`: salted password hashing, roles (Administrator, Dean, optional LIC) · *G66*
- [x] **T24** Login page + role-based access filter; seed default accounts in README (test passwords only) · *G66*

### Phase 4 – Admin panel (Dec 7 – 9)
- [x] **T25** `ModuleService`, `LecturerService` (incl. LIC email) · *G58*
- [x] **T26** `AdminController` + pages: modules, lecturers, semesters · *G58*
- [x] **T27** `QuestionService` (add, edit, deactivate, assign to session comes with T28) + pages · *G58*
- [x] **T28** `SessionService`, `SessionScheduler` (open/close windows, manual close, notify `SessionClosedListener`), enrolment + min-response settings + pages · *G58*

### Phase 5 – Student side (Dec 7 – 10)
- [x] **T29** `AccessCodeService`: generate batch, `verifyAndConsume` (single use) · *G68*
- [x] **T30** `QrCodeGenerator` (ZXing) + admin page to download QR/codes · *G68*
- [x] **T31** `ResponseValidator` (mandatory/optional, 1–5 range) · *G68*
- [x] **T32** `ResponseService`: consume code and save response in separate tables · *G70*
- [x] **T33** `FeedbackFormController` + responsive Bootstrap form (rating, MCQ, text), validation errors, confirmation page, link/QR landing page; test at 360 px · *G68*
- [x] **T34** `SampleDataGenerator` (35 synthetic anonymous responses, one module; opt-in demo mode) · *G55*

### Phase 6 – Analysis (Dec 4 – 9)
- [x] **T35** `StatisticsCalculator` written by hand: count, mean, median, mode, std dev, distribution + unit tests · *G59*
- [x] **T36** `AnalysisStrategy` + `RatingAnalysis` (polymorphic per question type) · *G59*
- [x] **T37** Section scores, overall score, response rate · *G59*
- [x] **T38** `AnalysisService` triggered on session close (Observer) · *G59*
- [x] **T39** `CommentAnalyzer`: keyword frequency, pos/neg/neutral word list, anonymised comment list · *G62*
- [x] **T40** Top 3 strengths / top 3 improvement areas · *G62*
- [x] **T41** `MinResponseChecker` (configurable threshold, no report below it, notify Administrator) · *G62*

### Phase 7 – Report (Dec 7 – 10)
- [x] **T42** `PdfReportGenerator` skeleton with dummy data: cover, executive summary · *G63*
- [x] **T43** `ChartBuilder` (JFreeChart): average per section + rating distribution; embed in PDF · *G63*
- [x] **T44** Tables, highlights, comments appendix, methodology note · *G63*
- [x] **T45** `ReportStorage`: file name contains module code, level, LIC, date · *G63*

### Phase 8 – Approval & audit (Dec 9 – 10)
- [x] **T46** `ApprovalService`: DRAFT → PENDING_APPROVAL → APPROVED / REJECTED; rejected report returns to Administrator · *G66*
- [x] **T47** `ReviewController` + Dean page: pending list, approval checkbox, reject with written comment · *G66*
- [x] **T48** `AuditLogService` (who, when, what; no student data) · *G66*

### Phase 9 – Email (Dec 10)
- [x] **T49** `EmailService` behind `NotificationService`, Mailtrap config via properties · *G78*
- [x] **T50** `RetryPolicy`, status SENT/FAILED/RETRYING stored, Administrator alert, **never send before APPROVED** · *G78*
- [x] **T51** Admin page showing delivery status · *G78*

### Phase 10 – Integration & feature complete (Dec 11)
- [x] **T52** Wire the full flow: create session → codes → submit → close → analyse → PDF → approve → email · *All*
- [x] **T53** End-to-end test + Sprint 3 demo · *G78*
- [x] **T54** Tag `v0.3` (feature complete)

### Phase 11 – Hardening & documents (Dec 12 – 17)
- [x] **T55** Regression checks for closed session, reused code, too few responses, and email failure · *All*
- [x] **T56** Test coverage ≥ 60 % on service + analysis (JaCoCo report) · *All*
- [x] **T57** Javadoc on all public classes/methods, naming clean-up · *All*
- [x] **T58** `docs/srs.md`, `docs/design.md` (use case, class, sequence, state diagram of report workflow, schema, pattern justification, OOP principles mapping) · *G55/G57*
- [x] **T59** `docs/test-plan.md` + `docs/user-manual.md` with screenshots · *G78*
- [ ] **T60** Group report (≤ 15 pages) with contribution table and **AI-use declaration**; demo video (≤ 10 min); sample report PDF; final ZIP; tag `v1.0` · *Leaders*

---

## 5. Daily commit plan

| Date | Focus | Tasks |
|---|---|---|
| Mon 30 Nov | Repo + skeleton | T01, T02, T05 |
| Tue 1 Dec | Config, enums, exceptions, interfaces | T03, T04, T06, T07 |
| Wed 2 Dec | Users, questions; schema | T08, T09, T16 |
| Thu 3 Dec | Factory, session, response domain | T10, T11, T12, T17 |
| Fri 4 Dec | Domain tests, repos start; statistics; hashing | T13, T14, T18, T35, T23 |
| Sat 5 Dec | Repos, anonymous tables, comments | T19, T20, T39, T15 |
| Sun 6 Dec | Repo tests, anonymity analysis, sprint 1 report | T21, T22, T34 |
| Mon 7 Dec | Login, admin master data, validator, PDF skeleton | T24, T25, T26, T31, T42 |
| Tue 8 Dec | Questions/sessions admin, student form, charts | T27, T28, T33, T43 |
| Wed 9 Dec | Access codes + QR, analysis service, approval | T29, T30, T36–T38, T46, T47 |
| Thu 10 Dec | Response service, strengths, storage, audit, email | T32, T40, T41, T44, T45, T48–T51 |
| Fri 11 Dec | Integration, demo, tag v0.3 | T52, T53, T54 |
| Sat 12 – Sun 13 Dec | Bug fixes | T55 |
| Mon 14 Dec | Coverage and tests | T56 |
| Tue 15 Dec | Javadoc, clean-up, README | T57 |
| Wed 16 Dec | SRS, design doc, test plan | T58, T59 |
| Thu 17 Dec | User manual, report, demo video, ZIP | T59, T60 |
| Fri 18 Dec | Final check, tag `v1.0`, upload **before 5 PM** | T60 |

The course plan expects feature complete at the end of Week 4 (about Dec 11), so this schedule is tight. Groups must work in parallel, and when you slip, cut polish rather than core flow: collection → analysis → PDF → approval → email must work end to end first. Optional bonus ideas (Dean dashboard, LIC portal, multi-language) only after T54.

---

## 6. Definition of done (each task)

1. Code compiles, no hard-coded secrets, config in properties.
2. At least one unit test for logic classes.
3. Javadoc on public methods.
4. Issue closed by PR; checkbox ticked here.
5. If it touches anonymity: confirmed that no IP, user-agent, session ID, precise timestamp or code link is stored.
