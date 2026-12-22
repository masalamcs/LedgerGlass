# LedgerGlass Java Edition

HTML, CSS and JavaScript in the browser, Java 21 + Spring Boot on the server, MySQL 8.4 for persistent data. No Python or Node.js installation is needed. This is a localhost college demonstration with fictional software contracts and public sample credentials.

## Run on Windows with Docker

1. Install Docker Desktop, start it in Linux container mode, and ensure it has internet access for the first build.
2. Extract this entire archive. Open the extracted folder containing pom.xml and Start.cmd.
3. Double-click Start.cmd. It creates local database secrets in .env, builds the Maven project (including core checks), starts MySQL and the Java application, waits for startup and opens http://127.0.0.1:8080/login.
4. Double-click Test.cmd while the project is running. If your Windows execution policy does not allow local scripts, run the checks using an interactive PowerShell session with the script contents, or use the manual test below. The test checks page routes, login for all four roles, permissions and rejected unauthenticated requests.
5. Stop.cmd stops the containers while retaining the MySQL volume and its records. Keep .env private and do not remove the volume.

If startup fails, use a terminal in this folder and run `docker compose logs --tail=100`. Port 8080 must be available. If Docker is not installed, use the native setup below.

## Native Java, Maven and MySQL setup

Install a JDK 21, Maven 3.9 and MySQL 8.4. Confirm `java -version`, `javac -version` and `mvn -v`. In MySQL Workbench, open database/setup.sql, replace both example passwords with the same private password, and execute the script using your local database administrator. This makes the ledgerglass and separate ledgerglass_test schemas. Open PowerShell inside the project:

```powershell
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Database password' -AsSecureString)).Password
mvn clean package
java -jar target/ledgerglass-1.0.0.jar
```

Open http://127.0.0.1:8080/login. In Eclipse, alternatively import as Existing Maven Projects and run LedgerGlassApplication with DB_PASSWORD set in the run configuration. Spring Boot serves the frontend directly.

## Sign in and manual test

All passwords are Glass@123. Choose a role on the login page to autofill it.

- Admin: admin@demo.in
- Finance: finance@demo.in
- Manager: manager@demo.in
- Employee: employee@demo.in

For a fresh demo, sign in as Employee and request Linear. Sign out and approve as Manager, then verify the assigned licence as Employee. As Admin, open Optimization, review Vercel and reduce its paid seats. The monthly estimate drops by INR 1,700. Stop and restart the app and confirm the change persists. Finance can edit budgets and export CSV. All data is fictional and the app does not contact external subscription providers.

## Database and testing

Flyway applies the SQL migration before Spring starts. Demo.java initializes 5 departments, 64 people, 12 contracts and 165 assigned licences when the database is empty. JPA XML maps the domain classes. LedgerService executes a transaction and invokes Ledger for authorization and business logic. OAuth2 Resource Server validates JWTs and BCrypt protects demo passwords.

Run `mvn test` to execute the core business checks. To run the separate Spring MockMvc + MySQL write/rollback test, use the native setup, ensure ledgerglass_test is a fresh test database, and run:

```powershell
$env:RUN_MYSQL_TESTS = 'true'
mvn test
Remove-Item Env:RUN_MYSQL_TESTS
```

The integration test uses ledgerglass_test rather than ledgerglass. The test transaction rolls back its demo changes. Do not point it at an existing operational database.

## Prebuilt application (optional)

The tested distribution includes `dist/ledgerglass-1.0.0.jar`, built with Maven and Java 21. If you already completed the native MySQL database setup, you can start this JAR without rebuilding. Run the PowerShell commands below from the project folder:

```powershell
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Database password' -AsSecureString)).Password
java -jar dist/ledgerglass-1.0.0.jar
```

Open http://127.0.0.1:8080/login. The first launch automatically applies the Flyway schema and seeds the demo records into MySQL. Keep the database running and stop the Java process with Ctrl+C. No Python or Node.js is required.

## Verification record

The full Spring Boot project was built with Apache Maven 3.9.11 and OpenJDK 21.0.2. MySQL Community Server 8.4.7 was installed in a temporary Linux workspace and used a real persistent data directory. Flyway applied the migration and Hibernate validated it. Both Maven tests passed without skips: the 26 business-logic checks and the MySQL integration test (including a four-role login, access request, approval, persisted licence, budget change and token invalidation). Live HTTP checks passed for all four roles, pages and permissions. A finance budget change was verified after restarting the Spring application, and the original sample budget was restored. See [TEST-RESULTS.md](../TEST-RESULTS.md).

The separate in-app browser could not reach the cloud server on port 8080; native Windows startup and interactive browser testing of this exact JAR still need local verification. The cloud database contains fictional demonstration records. It is not bundled with the project; the seed creates them automatically. Flyway's bundled version warns that MySQL 8.4 is newer than its tested support range, although the migration and validation succeeded during this test.
