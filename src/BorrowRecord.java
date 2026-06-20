
import java.time.LocalDate;

public class BorrowRecord {

    Book book;
    Member member;
    LocalDate borrowDate;
    LocalDate returnDate;

    public BorrowRecord(Book book, Member member) {
        this.book = book;
        this.member = member;
        this.borrowDate = LocalDate.now();
        this.returnDate = LocalDate.now().plusDays(14);
    }
    

}
