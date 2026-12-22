-- Exercise 1: AUCA_DB USERS Table Creation
CREATE TABLE USERS (
    FIRST_NAME VARCHAR2(50) NOT NULL,
    LAST_NAME VARCHAR2(50) NOT NULL,
    USER_NAME VARCHAR2(50) PRIMARY KEY,
    PASSWORD VARCHAR2(100) NOT NULL,
    ACCOUNT_STATUS CHAR(1) NOT NULL -- 'E' = Enabled, 'D' = Disabled
);

-- Insert Sample Users
-- Sample record omitted; insert your own synthetic test data.
-- Sample record omitted; insert your own synthetic test data.
-- Sample record omitted; insert your own synthetic test data.
-- Sample record omitted; insert your own synthetic test data.
-- Sample record omitted; insert your own synthetic test data.

COMMIT;
