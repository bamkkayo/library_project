package library.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import library.dao.BookDAO;
import library.dao.RentalDAO;
import library.dto.BookDTO;
import library.util.DBUtil;

public class LibraryService {

    // DAO 객체 생성
    private BookDAO bookDAO = new BookDAO();
    private RentalDAO rentalDAO = new RentalDAO();

    // 도서 등록 (단일 작업)
    public int addBook(BookDTO book) {
        return bookDAO.insert(book);
    }

    // 전체 조회
    public List<BookDTO> getAllBooks() {
        return bookDAO.selectAll();
    }

    // 도서 단건 조회

    public BookDTO getBookById(int bookId) {
        return bookDAO.selectById(bookId);
    }

    // 도서 대여
    public int rentBook(int bookId, int memberId) {

        Connection conn = null;

        try {
            // 커넥션 획득
            conn = DBUtil.getConnection();

            // 트랜잭션 시작 (자동으로 커밋을 해제시킨다.)
            conn.setAutoCommit(false);

            // 비즈니스 규칙: 대여 가능 여부 확인
            // 책이 존재해야 함
            // 상태가 "Y"(대여 가능) 이어야 함
            BookDTO book = bookDAO.selectById(conn, bookId);

            if (book == null || !"Y".equals(book.getStatus())) {
                // 대여 불가
                return 0;
            }

            // DAO 조립
            // 대여 테이블 insert
            // 도서 상태를 대여 중으로 변경
            rentalDAO.insert(conn, bookId, memberId);
            bookDAO.updateStatus(conn, bookId, "N");

            // 모든 작업 성공 시 커밋
            conn.commit();
            return 1;

        } catch (Exception e) {

            // 예외 발생 시 롤백
            try {
                if (conn != null)
                    conn.rollback();
            } catch (SQLException ex) {
            }
            return 0;

        } finally {

            // 자원 정리
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
            }
        }
    }

    // 도서 반납
    // 상태 변경 및 반납 날짜
    public int returnBook(int bookId) {

        Connection conn = null;

        try {
            // 커넥션 획득
            conn = DBUtil.getConnection();

            // 트랜잭션 시작
            conn.setAutoCommit(false);

            // 도서 상태를 다시 "Y"(대여 가능)으로 변경
            bookDAO.updateStatus(conn, bookId, "Y");

            // 대여 테이블에 반납일자 업데이트
            rentalDAO.updateReturnDate(conn, bookId);

            // 성공 시 커밋
            conn.commit();
            return 1;

        } catch (Exception e) {

            // 예외 발생 시 롤백
            try {
                if (conn != null)
                    conn.rollback();
            } catch (SQLException ex) {
            }
            return 0;

        } finally {

            // 자원 정리
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
            }
        }
    }
}