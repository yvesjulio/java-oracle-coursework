-- Library Book Borrowing and Fine Management System Table
CREATE TABLE library_borrowing (
    borrowing_id VARCHAR2(50) PRIMARY KEY,
    student_name VARCHAR2(100) NOT NULL,
    book_category VARCHAR2(50) NOT NULL,
    number_of_books NUMBER NOT NULL,
    borrowing_date DATE NOT NULL,
    return_date DATE NOT NULL,
    allowed_days NUMBER NOT NULL,
    overdue_days NUMBER NOT NULL,
    fine_rate NUMBER NOT NULL,
    late_return_fine NUMBER NOT NULL,
    administrative_fee NUMBER NOT NULL,
    category_surcharge NUMBER NOT NULL,
    total_fine NUMBER NOT NULL
);
COMMIT;
