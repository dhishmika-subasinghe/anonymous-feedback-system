# Demonstration script (target: 8 minutes)

Use a disposable local database and fictional examples only. Do not show passwords, SMTP credentials, student names, real email addresses, access-code lists, or real feedback.

## Before recording

1. Set local Administrator and Dean test accounts with `FEEDBACK_ADMIN_EMAIL`, `FEEDBACK_ADMIN_PASSWORD`, `FEEDBACK_DEAN_EMAIL`, and `FEEDBACK_DEAN_PASSWORD` in the same PowerShell window that will run Maven.
2. Start with demo mode enabled: `mvn spring-boot:run -Dspring-boot.run.arguments=--feedback.demo.seed=true`.
3. Confirm the log says it created 35 synthetic responses and that a PDF is in the configured report folder. Keep the database and PDF local.
4. Open the browser to `http://localhost:8081`. Use a narrow browser window for the student-form view if showing the mobile layout.

## Run of show

| Time | Screen/action | Explain |
|---|---|---|
| 0:00–0:40 | Home page and sign-in link | The application supports anonymous module feedback. Staff accounts are separate from student submissions. |
| 0:40–1:40 | Sign in as Administrator; show modules, lecturers, semesters | Master records are managed separately and can be selected when scheduling a session. |
| 1:40–2:30 | Questions page; show rating, multiple-choice, and free-text types | Questions are validated and can be deactivated without deleting old records. |
| 2:30–3:20 | Session details and generated sample session | A session binds a module, LIC, semester, date window, enrolment, response threshold, and selected questions. |
| 3:20–4:10 | Student feedback form (synthetic/open session only) | A one-use code allows one submission. The response stores answers and a calendar date, without a student or code identifier. Do not display the code itself. |
| 4:10–5:10 | Admin reports | When a session closes, the observer triggers analysis. The configured minimum count prevents a report from exposing small groups. |
| 5:10–6:15 | Open the sample PDF | Explain the aggregate statistics, charts, strengths, improvement points, and comment handling. Do not claim the word-list scrubber catches every indirect identity clue. |
| 6:15–7:10 | Dean review page | A Dean can approve or reject with a reason. Approval is required before the system attempts email delivery. |
| 7:10–8:00 | Delivery state and test results | Email delivery depends on private SMTP sandbox settings. Show the automated test summary instead of sending to a real LIC. Mention that service and analysis line coverage exceed 60%. |

## Safe fallback

If an account is unavailable, skip sign-in and show the recorded test results. If SMTP is not configured, show the FAILED delivery state and explain that the code prevents sending before approval. Do not edit the database by hand during the recording.

## Claims to avoid

- Do not say the system guarantees perfect anonymity; it avoids storing student identity and access-code links, but free-text can contain identifying details.
- Do not say live SMTP delivery was demonstrated unless a sandbox send was actually performed and verified.
- Do not call this a production deployment; it is a local coursework application.
