-- Bank Database & Table Creation Script
-- Run this script in Oracle SQL Developer / SQL*Plus

CREATE TABLE bank_account (
    account_id NUMBER PRIMARY KEY,
    account_number VARCHAR2(30) NOT NULL,
    account_type VARCHAR2(20) NOT NULL,
    customer_id NUMBER NOT NULL,
    balance NUMBER DEFAULT 0.00,
    currency VARCHAR2(10) DEFAULT 'RWF',
    status VARCHAR2(20) DEFAULT 'Active'
);

-- Insert Sample Data
-- Sample record omitted; insert your own synthetic test data.
-- Sample record omitted; insert your own synthetic test data.
-- Sample record omitted; insert your own synthetic test data.
-- Sample record omitted; insert your own synthetic test data.
-- Sample record omitted; insert your own synthetic test data.
-- Sample record omitted; insert your own synthetic test data.

COMMIT;
