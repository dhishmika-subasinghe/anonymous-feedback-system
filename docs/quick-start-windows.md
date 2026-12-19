# Windows quick start with TiDB

1. Make sure the TiDB instance is active and the current network IP is allowed in TiDB Cloud.
2. Double-click `run-tidb.bat` in the project folder.
3. On the first run, enter the TiDB username/password and the existing Administrator and Dean emails/passwords. The JDBC URL defaults to this project's TiDB endpoint; press Enter to keep it unless the endpoint has changed.
4. The launcher saves passwords encrypted for the current Windows account in `.local-tidb-settings.xml` (ignored by Git), starts the MySQL profile, and opens `http://localhost:8081` when the app is ready.
5. Keep the launcher window open while presenting. Press Ctrl+C in that window to stop the app.

The bootstrap email/password values create accounts only when those emails are not already in the database; they do not reset existing accounts. To replace the saved local settings, close the launcher and delete `.local-tidb-settings.xml`, then double-click the BAT again. Never add that settings file or any password to Git.

If startup fails with “not allowed to connect,” update TiDB Cloud's authorized network list for the current IP. Do not leave an allow-all (`0.0.0.0–255.255.255.255`) rule enabled after testing. If startup fails with “Access denied,” confirm the saved TiDB username/password. If port 8081 is already in use, stop the other app window first.

The launcher deliberately keeps the login hint disabled. Use the Administrator and Dean credentials entered during setup; the app does not print passwords in the console or expose them on the login page.
