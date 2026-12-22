CREATE TABLE departments (
 lg_id INT PRIMARY KEY, lg_name VARCHAR(80) NOT NULL UNIQUE,
 lg_budget INT NOT NULL CHECK (lg_budget > 0)
);
CREATE TABLE members (
 lg_id INT PRIMARY KEY, lg_name VARCHAR(100) NOT NULL, lg_email VARCHAR(150) NOT NULL UNIQUE,
 lg_role VARCHAR(20) NOT NULL CHECK (lg_role IN ('Admin','Finance','Manager','Employee')),
 lg_dept INT NOT NULL, FOREIGN KEY(lg_dept) REFERENCES departments(lg_id)
);
CREATE TABLE credentials (
 member_id INT PRIMARY KEY, password_hash VARCHAR(100) NOT NULL, token_version INT NOT NULL,
 FOREIGN KEY(member_id) REFERENCES members(lg_id)
);
CREATE TABLE subscriptions (
 lg_id INT PRIMARY KEY, lg_name VARCHAR(60) NOT NULL UNIQUE, lg_plan VARCHAR(60) NOT NULL,
 lg_dept INT NOT NULL, lg_price INT NOT NULL CHECK(lg_price>0),
 lg_seats INT NOT NULL CHECK(lg_seats BETWEEN 1 AND 10000),
 lg_cycle VARCHAR(10) NOT NULL CHECK(lg_cycle IN ('Monthly','Annual')),
 lg_renewal VARCHAR(10) NOT NULL, lg_active BIT(1) NOT NULL,
 FOREIGN KEY(lg_dept) REFERENCES departments(lg_id), INDEX due_dates(lg_active,lg_renewal)
);
CREATE TABLE licenses (
 lg_id VARCHAR(50) PRIMARY KEY, lg_app INT NOT NULL, lg_person INT NOT NULL,
 lg_used VARCHAR(10) NOT NULL, UNIQUE(lg_app,lg_person),
 FOREIGN KEY(lg_app) REFERENCES subscriptions(lg_id), FOREIGN KEY(lg_person) REFERENCES members(lg_id)
);
CREATE TABLE requests (
 lg_id INT PRIMARY KEY, lg_app INT NOT NULL, lg_person INT NOT NULL, lg_reason VARCHAR(300) NOT NULL,
 lg_created VARCHAR(10) NOT NULL, lg_status VARCHAR(12) NOT NULL CHECK(lg_status IN ('Pending','Approved','Declined')),
 lg_reviewer INT, open_person INT GENERATED ALWAYS AS (IF(lg_status='Pending',lg_person,NULL)) STORED,
 UNIQUE(lg_app,open_person), FOREIGN KEY(lg_app) REFERENCES subscriptions(lg_id),
 FOREIGN KEY(lg_person) REFERENCES members(lg_id), FOREIGN KEY(lg_reviewer) REFERENCES members(lg_id)
);
CREATE TABLE spend_history (
 lg_id VARCHAR(50) PRIMARY KEY, lg_month VARCHAR(10) NOT NULL, lg_app INT NOT NULL, lg_dept INT NOT NULL,
 lg_cost BIGINT NOT NULL CHECK(lg_cost>=0), UNIQUE(lg_month,lg_app),
 FOREIGN KEY(lg_app) REFERENCES subscriptions(lg_id), FOREIGN KEY(lg_dept) REFERENCES departments(lg_id)
);
CREATE TABLE audit_log (
 lg_id INT PRIMARY KEY, lg_actor INT NOT NULL, lg_event VARCHAR(500) NOT NULL,
 lg_stamp VARCHAR(30) NOT NULL, FOREIGN KEY(lg_actor) REFERENCES members(lg_id)
);
