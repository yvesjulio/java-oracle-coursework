-- Student Registration Table
CREATE TABLE student_registration (
    registration_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR2(50) NOT NULL,
    last_name VARCHAR2(50) NOT NULL,
    dob VARCHAR2(30) NOT NULL,
    gender VARCHAR2(10) NOT NULL,
    course VARCHAR2(50) NOT NULL,
    fees VARCHAR2(20) NOT NULL
);
COMMIT;
