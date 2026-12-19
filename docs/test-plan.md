# Group E — Test plan

## How to run

From the repository root, run `mvn test`. The full run also produces a JaCoCo report at `target/site/jacoco/index.html`.

## Coverage snapshot

After `mvn package` on `main` on 19 Dec 2026 (BUILD SUCCESS; 133 tests):

- Service package line coverage: **89.7%** (356 / 397 lines).
- Analysis package line coverage: **96.5%** (250 / 259 lines).
- Total suite: **133 tests, 0 failures, 0 errors, 0 skipped**.

The master-data admin integration test also creates, edits, lists, and deletes synthetic module, lecturer, and semester records through the web routes.

These figures are a snapshot from the final local verification on 19 Dec 2026. Regenerate them after further code changes.

## Test groups

| Area | What is checked |
|---|---|
| Domain | Validation, question types, session states, one-use response shape, report state |
| Repositories | JDBC save/load behavior, schema migration, no response-to-access-code relationship |
| Services | Authentication and hashing, question/session rules, access-code consumption, response validation, analysis, report approval, retry handling |
| Web | Login/session role checks, Administrator pages, student form submission |
| PDF | PDF text, charts/pages, report naming, rejection when under the privacy threshold |
| Workflow integration | Create a synthetic question/session, save six anonymous answers, close session, run analysis, create a PDF, and verify it enters Dean review |

## Important edge cases covered

- Missing, invalid, or duplicate question answers.
- A session that is not open or a code that has already been used.
- Empty analysis, invalid enrolment, malformed ratings, invalid choice values.
- Response count below the report threshold.
- Report approval from the wrong state and rejection without a written reason.
- Attempted email before approval, successful email, and a retryable send failure.

All test content is synthetic. Automated SMTP success checks use a test double. A manual local SMTP demo also captured the approved email with one PDF attachment and showed SENT after one attempt. See [local email demo](local-email-demo.md). No external email provider was used.
