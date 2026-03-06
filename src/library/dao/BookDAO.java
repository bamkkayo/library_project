package library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import library.dto.BookDTO;
import library.util.DBUtil;

public class BookDAO {

    // 단일 등록
    /**
     * 도서 정보를 DB에 등록한다.
     * 
     * book 등록할 도서 정보
     * return 성공 시 1, 실패 시 0
     */
    public int insert(BookDTO book) {
        String sql = "INSERT INTO BOOKS(title, author, status) VALUES (?, ?, 'Y')";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            return 0;
        }
    }

    // 전체 조회
    /**
     * 전체 도서 목록을 조회한다.
     * 
     * BOOKS 테이블의 전체 데이터 리스트
     */
    public List<BookDTO> selectAll() {

        List<BookDTO> list = new ArrayList<>();
        String sql = "SELECT * FROM BOOKS";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(new BookDTO(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("status")));
            }

        } catch (SQLException e) {
        }

        return list;
    }

    // 단일 조회
    /**
     * 특정 도서 1건을 조회한다. (트랜잭션 처리용)
     * 
     * conn Service에서 전달받은 Connection
     * bookId 조회할 도서 번호
     * return 해당 도서 객체 (없으면 null)
     * throws SQLException로 예외 처리
     */

    public BookDTO selectById(Connection conn, int bookId) throws SQLException {

        String sql = "SELECT * FROM BOOKS WHERE book_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return new BookDTO(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("status"));
                }
            }
        }

        return null;
    }

    // 선택 조회 (단건 조회 - 내부에서 Connection 생성)
    /**
     * 도서 번호(book_id)를 기준으로 도서 1건을 조회한다.
     * 
     * 내부에서 DBUtil을 통해 Connection을 직접 생성하여
     * SELECT 쿼리를 실행한 뒤 BookDTO 객체로 반환한다.
     * 
     * 해당 도서가 존재하지 않을 경우 null을 반환한다.
     * 
     * bookId 조회할 도서 번호 (pk)
     * return 조회된 BookDTO 객체 (없으면 null)
     */
    public BookDTO selectById(int bookId) {

        String sql = "SELECT * FROM BOOKS WHERE book_id = ?";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new BookDTO(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("status"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 상태변경
    /**
     * 도서의 대여 상태를 변경한다.
     * (예: y -> 대여 가능, n -> 대여 중)
     * 
     * conn Service에서 전달받은 Connection
     * bookId 상태를 변경할 도서 번호
     * status 변경할 상태 값
     * return 변경된 행의 개수
     * throws SQLException로 예외 처리
     */
    public int updateStatus(Connection conn, int bookId, String status) throws SQLException {

        String sql = "UPDATE BOOKS SET status = ? WHERE book_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, bookId);
            return pstmt.executeUpdate();
        }
    }
}
