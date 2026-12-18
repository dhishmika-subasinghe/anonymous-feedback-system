# MySQL setup

The project can use either its default local H2 database or a MySQL 8 database. The
MySQL profile uses the same JDBC repositories and creates the application's tables when
it connects for the first time.

## Before starting

Create a MySQL database and a database user with permission to create and update tables.
For an online database, copy the provider's JDBC host, port, database name, username,
password, and SSL requirements. Do not put those values in Git or send passwords in chat.

The application expects a JDBC URL in this shape:

```text
jdbc:mysql://HOST:PORT/DATABASE?sslMode=REQUIRED
```

Use the host, port, database name, and SSL option supplied by the provider. Keep the
username and password in their own environment variables.

## Run in PowerShell

In the same PowerShell window, set the values privately, then start the application:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'mysql'
$env:FEEDBACK_MYSQL_URL = 'jdbc:mysql://HOST:PORT/DATABASE?sslMode=REQUIRED'
$env:FEEDBACK_MYSQL_USERNAME = 'YOUR_DATABASE_USER'
$env:FEEDBACK_MYSQL_PASSWORD = 'YOUR_DATABASE_PASSWORD'
mvn spring-boot:run
```

Replace the example values with the database provider's details. These environment
settings apply only to that PowerShell window. Never commit them to the repository.

## Notes

- The first MySQL startup creates the tables from `schema-mysql.sql`.
- H2 and MySQL are separate databases; this profile does not copy existing H2 records.
- Keep backups of any database with project data before changing its schema.
- Feedback answers and access-code hashes remain in separate tables with no link between
  them, preserving the project's anonymity design.
- Live email is configured separately through SMTP variables in `application.properties`.
  The assignment requires approved reports to be emailed to the Lecturer in Charge, but
  this configuration file does not contain real mail credentials.
