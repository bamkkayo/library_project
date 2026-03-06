package library.dto;

public class BookDTO {

    // 조회용 데이터 전달 객체
    private int bookId;
    private String title;
    private String author;
    private String status;

    public BookDTO() {
    }

    public BookDTO(int bookId, String title, String author, String status) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.status = status;
    }

    // getter
    public int getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return bookId + " | " + title + " | " + author + " | " + status;
    }
}
