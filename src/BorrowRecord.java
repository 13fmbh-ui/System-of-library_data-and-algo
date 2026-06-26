
import java.time.LocalDate;

// Req 1 & 2: Transaction Entity - Representation of a Book Borrowing Record
// Time Complexity for record allocation: O(1)
public class BorrowRecord {

    Book book;
    Member member;
    int queuecount;       // Unique absolute ticket count sequence for tie-breaking in Heap
    LocalDate borrowDate; // Automated checkout day snapshot
    LocalDate returnDate; // Estimated expiration date timeline
    boolean isReturned;   // Functional flag determining active vs completed transaction status

    // Constructor allocating an independent transaction instance in memory
    // Time Complexity: O(1)
    public BorrowRecord(Book book, Member member) {
        this.book = book;
        this.member = member;
        this.borrowDate = LocalDate.now();              // Captures system current date time automatically
        this.returnDate = LocalDate.now().plusDays(14); // Assigns standard 2-week return policy timeline
        this.isReturned = false;                         // Fresh records are initially active (not returned)
    }
}
