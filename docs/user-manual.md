# Group E — Local user manual

## Start the application

1. Install JDK 17 or later and Maven 3.9 or later.
2. In a private PowerShell session, set `FEEDBACK_ADMIN_EMAIL` and `FEEDBACK_ADMIN_PASSWORD`. To create the Dean account too, set `FEEDBACK_DEAN_EMAIL` and `FEEDBACK_DEAN_PASSWORD`.
3. Run `mvn test`, then `mvn spring-boot:run` from the repository folder.
4. Open [http://localhost:8081](http://localhost:8081). Sign in at `/login` with the local test account.

The home page links to Administrator pages and Dean review. Staff pages require the matching role. If you are signed in with another role, sign out and sign in again with the appropriate account.

Use only synthetic names, modules, emails, and student counts in a demonstration. Never put passwords or SMTP credentials into Git.

### Optional synthetic report demo

To generate an example report without typing 35 answers by hand, start a clean local copy with the opt-in demo flag:

```
mvn spring-boot:run -Dspring-boot.run.arguments=--feedback.demo.seed=true
```

The app creates a synthetic feedback session, stores 35 answers with no student or access-code IDs, closes the session, and creates a report in the configured report folder. The report enters the Dean review queue. The flag is off by default; do not use it against a database containing real coursework data.

A synthetic example of the generated report is available at [sample-feedback-report-demo.pdf](samples/sample-feedback-report-demo.pdf). It contains fictional module and lecturer details only.

## Administrator workflow

1. Add modules, lecturers, and semester labels.
2. Add questions. Choose Rating (1–5), Multiple choice, or Free text. Give rating questions the section labels you want in the report, such as `LECTURER` or `MODULE`.
3. Schedule a session and choose its questions, enrolment, times, and minimum response count.
4. Open the session details and generate a batch of one-use codes. Download the ZIP and distribute each code/link separately through the course-approved channel. Do not keep a mapping from student to code.
5. When the session closes, check `/admin/reports`. Eligible sessions get a PDF and enter the Dean queue. An under-threshold session is withheld.
6. If the Dean returns a report with a reason, review it with the team before preparing a corrected report.
7. Check the email delivery state on `/admin/reports`. If SMTP is set up and a send failed, use **Try email again**. Never distribute an unapproved PDF manually.

## Student workflow

1. Open the provided feedback URL or QR code and enter/use the one-use code as directed.
2. Answer the displayed questions and submit once.
3. The confirmation page means the response was accepted. The application does not ask for a student account or name in this flow.

## Dean workflow

1. Sign in with the Dean account.
2. Open `/dean/reports` and download a pending PDF.
3. Review the aggregate results and comments. Approve to allow email delivery, or reject with a clear reason for the Administrator.

## Email configuration

For a local coursework demo, follow [Local email delivery demo](local-email-demo.md). For an external sandbox such as Mailtrap, set `FEEDBACK_SMTP_HOST`, `FEEDBACK_SMTP_PORT`, `FEEDBACK_SMTP_USERNAME`, `FEEDBACK_SMTP_PASSWORD`, and optionally `FEEDBACK_MAIL_FROM` in the local environment. Restart the app after setting them. With no SMTP configuration, the report remains approved but delivery is shown as failed and no email is sent.

## Screenshots

Use synthetic data for screenshots. Do not show real student records, email/password fields, SMTP settings, QR/access-code values, or local file paths.

### Administrator question list

The list shows synthetic rating and free-text questions.

![Administrator question list with synthetic rating and free-text questions](screenshots/admin-questions.png)

### Session management

The scheduled session appears alongside the completed demo session.

![Feedback sessions](screenshots/admin-sessions.png)

The details page lists the selected questions and session settings.

![Session details](screenshots/admin-session-details.png)

### Student submission

The student completes the anonymous form and receives a confirmation after submitting.

![Anonymous feedback form](screenshots/student-feedback-form.png)

![Submission confirmation](screenshots/student-confirmation.png)

### Report review and delivery

The Administrator can see reports awaiting approval.

![Pending report](screenshots/admin-reports-pending.png)

The Dean reviews the report and approves it.

![Dean review](screenshots/dean-review.png)

![Approval confirmation](screenshots/dean-approved.png)

After approval, the Administrator sees the delivery status. In this demo the email is retrying because a real SMTP sandbox was not configured.

![Delivery status](screenshots/admin-delivery-status.png)

### Local email capture

The local SMTP demo captured the approved report PDF. The report list showed SENT after one attempt. See [Local email delivery demo](local-email-demo.md) for the steps.

![Local SMTP delivery status](screenshots/admin-delivery-sent.png)
