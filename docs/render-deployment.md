# Public coursework demo deployment

This project can run as a Docker web service on Render and use the existing MySQL-compatible TiDB database. The Render free service is suitable for a temporary coursework demonstration, not a production service: it sleeps after 15 minutes without requests, can take about a minute to wake, and its local files are temporary. PDF report files saved on the service can disappear after a restart or sleep. See [Render's free plan limits](https://render.com/docs/free).

## Before connecting the repository

1. Push the reviewed project changes to the GitHub repository.
2. In Render, choose **New → Blueprint** and select the repository. Render reads `render.yaml` and proposes one free Docker web service.
3. Before creating it, prepare the environment values requested by the Blueprint:
   - `FEEDBACK_MYSQL_URL`: TiDB's JDBC URL, for example `jdbc:mysql://HOST:4000/feedback_system?sslMode=VERIFY_IDENTITY` using the actual host and database name from TiDB.
   - `FEEDBACK_MYSQL_USERNAME` and `FEEDBACK_MYSQL_PASSWORD`: use a dedicated application database account, not a root account, where possible.
   - `FEEDBACK_ADMIN_EMAIL` and `FEEDBACK_ADMIN_PASSWORD`: a new coursework-demo Administrator account.
   - `FEEDBACK_DEAN_EMAIL` and `FEEDBACK_DEAN_PASSWORD`: a separate coursework-demo Dean account.
4. Enter secrets only in Render's environment settings. Do not commit them or send them in chat. Use fresh passwords for the hosted demo; rotate any database password that has been exposed in a screenshot or chat.
5. Confirm the Blueprint values and create the service. Render supplies `RENDER_EXTERNAL_URL`; the application uses it for QR links and uses Render's `PORT` for its web server.

## TiDB network access

The database must accept connections from the deployed web service. Render's free service uses shared outbound IP ranges that can change with region/platform updates. Check the service's **Connect → Outbound** panel for the current ranges, then consider whether that database access scope is acceptable before adding it to TiDB's authorized networks. Do not leave a broad all-IPv4 database rule enabled. If the database provider cannot safely allow the required ranges, keep the app local for the demo or choose a host/database setup with a controlled network path.

## After deployment

1. Wait for Render to show the deployment as **Live** and open its generated HTTPS address.
2. Sign in using the Administrator account entered in Render.
3. Open a scheduled session, go to **Access codes and QR**, and generate a fresh small batch for a phone scan test.
4. Scan the QR from a phone that can reach the site. It should open the public HTTPS feedback link. QR codes generated before deployment still contain the old address and must be regenerated.
5. Do not use real student identities or real feedback in this temporary public demo.

The free service may be asleep on first visit and may lose report PDF files after a restart. Do not present it as an always-available production deployment. Render free services also block outbound SMTP ports 465 and 587; the app's live email-delivery flow needs an allowed email-provider API or an SMTP service on an allowed port before claiming real email has been demonstrated.
