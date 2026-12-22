# LedgerGlass full-stack verification

Tested on 19 December 2026 using a real MySQL 8.4.7 server in the Linux cloud execution workspace.

| Component | Version / result |
|---|---|
| Java | OpenJDK 21.0.2 |
| Maven | Apache Maven 3.9.11 |
| Spring Boot | 3.5.7 |
| Database | MySQL Community Server 8.4.7 |
| Hibernate | 6.6.33.Final |
| Maven package | BUILD SUCCESS |
| Maven tests with RUN_MYSQL_TESTS=true | 2 tests, 0 failures, 0 errors, 0 skipped |
| Core business checks | 26 passed |
| Flyway migration | Version 1 applied successfully |
| Hibernate schema validation | Passed |
| Live Spring Boot HTTP server | Started on port 8080 |
| Four role logins and scoped state | Passed |
| Unauthenticated/wrong-password rejection | Passed |
| Employee budget authorization | Passed |
| Live database update | Passed |
| Database persistence after application restart | Passed |
| Logout revocation | Passed |

The database query confirmed 12 software contracts, 165 assigned licences, 64 people and one successful Flyway migration. The integration test uses a separate ledgerglass_test schema and rolls back its changes. The live finance budget was updated, checked after restarting Spring Boot, and restored.

## Maven test report excerpts

-------------------------------------------------------------------------------
Test set: in.ledgerglass.LedgerTest
-------------------------------------------------------------------------------
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.020 s -- in in.ledgerglass.LedgerTest
-------------------------------------------------------------------------------
Test set: in.ledgerglass.MySqlTest
-------------------------------------------------------------------------------
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 19.38 s -- in in.ledgerglass.MySqlTest

## Remaining verification

The user's browser and the Linux execution namespace are separate. Browser requests to localhost:8080 returned 404 despite the application responding successfully to HTTP checks within the execution workspace. Windows Docker and native installation paths were prepared but have not been run on the user's Windows laptop. The prebuilt JAR is the same JAR used in the live API test. MySQL data is recreated by the SQL migration and Java seed. The ZIP contains no generated database passwords or database credentials other than the intentional fictional demo login passwords.

Flyway warned that its bundled version does not formally list MySQL 8.4 among its tested versions; schema migration and validation succeeded in both the integration and main databases.
