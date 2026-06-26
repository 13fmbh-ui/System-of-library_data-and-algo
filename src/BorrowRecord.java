
import java.time.LocalDate;

public class BorrowRecord {

    Book book;
    Member member;
    int queuecount;
    LocalDate borrowDate;
    LocalDate returnDate;
    boolean isReturned;
    // ⬇️ الإضافة الجديدة: متغير لحفظ رغبة الطالب في استقبال الرسائل
    boolean wantsNotification;

    public BorrowRecord(Book book, Member member) {
        this.book = book;
        this.member = member;
        this.borrowDate = LocalDate.now();
        this.returnDate = LocalDate.now().plusDays(14);
        this.isReturned = false;
        this.wantsNotification = false; // القيمة الافتراضية
    }
}
