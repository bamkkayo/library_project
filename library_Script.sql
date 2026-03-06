DROP TABLE IF EXISTS RENTALS;
DROP TABLE IF EXISTS BOOKS;

-- 도서 테이블 

CREATE TABLE BOOKS (
    book_id INT AUTO_INCREMENT PRIMARY KEY,   -- 도서 번호 (PK)
    title VARCHAR(100) NOT NULL,              -- 도서 제목
    author VARCHAR(100) NOT NULL,             -- 저자
    status CHAR(1) DEFAULT 'Y' NOT NULL       -- Y: 대여 가능 / N: 대여 중
);


-- 대여 테이블
CREATE TABLE RENTALS (
    rental_id INT AUTO_INCREMENT PRIMARY KEY, -- 대여번호 (PK)
    book_id INT NOT NULL,					  -- 도서 번호 (FK)
    member_id INT NOT NULL,					  -- 회원 번호
    rent_date DATE NOT NULL DEFAULT (CURRENT_DATE()), -- 대여일
    return_date DATE DEFAULT NULL,					  -- 반납일

    CONSTRAINT fk_rentals_book
        FOREIGN KEY (book_id)
        REFERENCES BOOKS(book_id)
        ON DELETE CASCADE
);

show tables;