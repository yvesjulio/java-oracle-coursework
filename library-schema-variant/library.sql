CREATE TABLE book_borrowing (
    borrowing_id NUMBER(10) PRIMARY KEY,
    student_reg_no VARCHAR2(20) NOT NULL,
    book_title VARCHAR2(100) NOT NULL,
    borrowing_date DATE NOT NULL,
    due_date DATE NOT NULL,
    actual_return_date DATE,
    overdue_days NUMBER(5) DEFAULT 0,
    fine_amount NUMBER(10) DEFAULT 0,
    status VARCHAR2(10) DEFAULT 'BORROWED',
    CONSTRAINT check_status CHECK (status IN ('BORROWED', 'RETURNED'))
);
-- Sample record omitted; insert your own synthetic test data.
-- Sample record omitted; insert your own synthetic test data.
-- Sample record omitted; insert your own synthetic test data.
COMMIT;

CREATE OR REPLACE PROCEDURE process_book_return (
    p_borrowing_id IN NUMBER,
    p_return_date IN DATE,
    p_overdue_days OUT NUMBER,
    p_fine_amount OUT NUMBER
)
AS
    v_borrowing_date DATE;
    v_due_date DATE;
    v_status VARCHAR2(10);
BEGIN
    IF p_return_date IS NULL THEN
        RAISE_APPLICATION_ERROR(-20001, 'Return date cannot be empty.');
    END IF;

    SELECT borrowing_date, due_date, status
    INTO v_borrowing_date, v_due_date, v_status
    FROM book_borrowing
    WHERE borrowing_id = p_borrowing_id
    FOR UPDATE;

    IF v_status = 'RETURNED' THEN
        RAISE_APPLICATION_ERROR(-20002, 'This book has already been returned.');
    END IF;

    IF TRUNC(p_return_date) < TRUNC(v_borrowing_date) THEN
        RAISE_APPLICATION_ERROR(-20003, 'Return date cannot be before borrowing date.');
    END IF;

    p_overdue_days := GREATEST(TRUNC(p_return_date) - TRUNC(v_due_date), 0);
    p_fine_amount := p_overdue_days * 500;

    UPDATE book_borrowing
    SET actual_return_date = TRUNC(p_return_date),
        overdue_days = p_overdue_days,
        fine_amount = p_fine_amount,
        status = 'RETURNED'
    WHERE borrowing_id = p_borrowing_id;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-20004, 'Borrowing ID does not exist.');
END process_book_return;
/

SELECT * FROM book_borrowing ORDER BY borrowing_id;
