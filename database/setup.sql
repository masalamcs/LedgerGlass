-- Optional native setup only. Replace BOTH occurrences of the example password first.
CREATE DATABASE IF NOT EXISTS ledgerglass CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS ledgerglass_test CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER IF NOT EXISTS 'ledger_app'@'localhost' IDENTIFIED BY 'ReplaceWithYourOwnSecret!42';
CREATE USER IF NOT EXISTS 'ledger_app'@'127.0.0.1' IDENTIFIED BY 'ReplaceWithYourOwnSecret!42';
GRANT ALL PRIVILEGES ON ledgerglass.* TO 'ledger_app'@'localhost','ledger_app'@'127.0.0.1';
GRANT ALL PRIVILEGES ON ledgerglass_test.* TO 'ledger_app'@'localhost','ledger_app'@'127.0.0.1';
