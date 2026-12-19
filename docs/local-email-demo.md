# Group E — Local email delivery demo

The demo SMTP server captures mail on your computer. It accepts only recipients ending in `.test` and never forwards messages. Python 3 and Java 17 or later are required.

## Start the capture server

From the repository folder, open PowerShell and run:

```powershell
python tools/demo-smtp.py
```

The default port is 1025. Captured `.eml` messages are saved in the `feedback-demo-mail` folder under your system temporary directory. Keep this window open.

## Start the application

In a second PowerShell window, from the repository folder:

```powershell
mvn package
$env:SPRING_DATASOURCE_URL = 'jdbc:h2:mem:feedback-demo;DB_CLOSE_DELAY=-1'
$env:FEEDBACK_ADMIN_EMAIL = 'demo.admin@example.test'
$env:FEEDBACK_DEAN_EMAIL = 'demo.dean@example.test'
$env:FEEDBACK_ADMIN_PASSWORD = Read-Host 'Choose a temporary demo password'
$env:FEEDBACK_DEAN_PASSWORD = $env:FEEDBACK_ADMIN_PASSWORD
$env:FEEDBACK_DEMO_LOGIN_HINT = 'true'
$env:FEEDBACK_REPORT_DIR = "$env:TEMP\feedback-demo-reports"
$env:SPRING_MAIL_HOST = '127.0.0.1'
$env:SPRING_MAIL_PORT = '1025'
$env:FEEDBACK_MAIL_FROM = 'demo.system@example.test'
java -jar target/anonymous-feedback-system-0.1.0-SNAPSHOT.jar --server.port=18085 --feedback.demo.seed=true --spring.mail.properties.mail.smtp.auth=false --spring.mail.properties.mail.smtp.starttls.enable=false
```

These mail settings apply only to this local demo process. The in-memory database is discarded when the application stops.

## Approve and inspect

1. Open [the sign-in page](http://localhost:18085/login) and sign in as the demo Dean using the temporary password.
2. Approve the pending report. The capture window should report one message with a PDF attachment.
3. Sign in as the demo Administrator and open [the report list](http://localhost:18085/admin/reports). The report should show `APPROVED` and `SENT`.
4. Open the captured `.eml` file from the temporary folder to inspect the recipient, subject and PDF attachment.
5. Stop both processes with Ctrl+C when finished. The captured files remain in the temporary folder until you remove them.

![Local SMTP delivery confirmed in the Administrator report list](screenshots/admin-delivery-sent.png)
