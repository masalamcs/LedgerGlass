## LedgerGlass 1.0.0 · Java edition

Review software costs, approve access requests, compare budgets and model renewal savings across five sample departments.

Download `ledgerglass-1.0.0.jar` and `SHA256SUMS.txt` from this release. Compare the checksum with `Get-FileHash .\ledgerglass-1.0.0.jar -Algorithm SHA256` in PowerShell.

Use Java 21 and MySQL 8.4. Follow the native database setup in the source archive's README, set DB_PASSWORD and run `java -jar .\ledgerglass-1.0.0.jar` from the download folder. Open http://127.0.0.1:8080/login. Maven is only needed to rebuild from source.

The demo uses fictional data and shared role accounts. Changes persist in the configured database. All savings are estimates. No vendor purchases or cancellations occur.
