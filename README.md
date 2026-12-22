# Java Programming and Oracle JDBC — coursework collection

**Course:** INSY 8312 Java Programming. Student exercises, assignment solutions and revision applications recovered from the laptop. Each exercise is independent; this folder is not a single monolithic app. The underlying JDBC and GUI code is preserved where possible, with database credentials replaced by environment variables.

## Tasks (paraphrased from the implementations)
- Bank account: retrieve and display account data with JDBC.
- Loan application and student registration: build Swing forms, validate input and persist records into Oracle.
- Login, hospital billing and library: practice database-connected forms and business calculations; record return and borrowing operations.
- Sales incentive and order lines: use callable statements and queries, process results and model sales data.
- Employee salary and insurance revision: practice SQL/JDBC and calculations using classroom tables.
- Collections and Swing exercises: practice language fundamentals and GUI building.

## Local setup
Use a JDK and a locally installed Oracle JDBC driver. The source folders may contain classes with the same name, so compile/run one exercise at a time. Use an isolated development Oracle schema, not SYSTEM, and adapt the schemas in `exercises/database_scripts/`. The DB-backed exercises that use environment variables expect:

```bash
export DB_URL='jdbc:oracle:thin:@localhost:1521/XEPDB1'
export DB_USER='your_dev_schema'
export DB_PASSWORD='your_local_password'
```

Run the appropriate SQL script first and insert your own **synthetic** test records; seed rows with potentially private records or passwords were removed. Supply Oracle's JDBC driver through the classpath or a local Maven dependency (JARs are not distributed). Some assignment-specific table scripts are not available in executable SQL form in this collection; inspect the queries and recreate a local test schema if needed.

## Notes
- These are student solutions, not production apps. The login exercise compares password values directly; it demonstrates JDBC, not secure authentication. Use only disposable local credentials.
- The original SaleRecord.java had two visibly corrupted long lines; the public copy removes them and restores the Java time import so the class definition is readable. No original file was altered.
- No database connection or full runtime validation was performed during packaging.

### Assignment 1 questions — actual source brief, paraphrased
- Q1: create the bank-account table and a reusable JDBC connection; use a prepared statement to display active accounts whose balances exceed RWF 100,000, iterating through a result set and closing resources.
- Q2: design a welfare member loan form; maximum borrowing is five times contribution, term is 1–3 years, loan amount at least RWF 1,000 and within the calculated limit. Calculate principal and interest according to the supplied classroom formula, validate input and insert the result into the database.
- Q3: create a course registration form with personal details, course-dependent fees and a required terms checkbox, then save the registration.

The assignment brief required selecting one question for submission; additional solutions are presented as practice, without claiming all were assessed. Other exercises are described according to the recovered code.
