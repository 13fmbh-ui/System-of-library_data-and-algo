import java.time.LocalDate;
import java.util.*;
public class systemOfLibrary {

    BookTree bookTree;
    BorrowRecordQueue waitingQueue; 
    ArrayList<BorrowRecord> activeRecords;

    public systemOfLibrary() {
        this.bookTree = new BookTree();
        this.waitingQueue = new BorrowRecordQueue();
        this.activeRecords = new ArrayList<>(); 
    }

    public int countCurrentBorrowsForMember(int memberId) {
        int count = 0;
        for (BorrowRecord record : activeRecords) {
            if (record.member.id == memberId && !record.isReturned) {
                count++; 
            }
        }
        return count; 
    }

    public boolean ReturnBorrowsForMember(int memberId, int isbn) {
        for (BorrowRecord record : activeRecords) {
            if (record.member.id == memberId && record.book.isbn == isbn && !record.isReturned) {
                record.isReturned = true; 
                return true; 
            }
        }
        return false; 
    }

    public void borrowBook(Member member, int isbn) {
        Book targetBook = bookTree.search(isbn); 
        
        int currentBorrows = countCurrentBorrowsForMember(member.id);
        if (currentBorrows >= 3) {
            System.out.println("Operation Rejected: Member " + member.id + " has exceeded the borrow limit (Max 3 books).");
            return;
        }

        if (targetBook == null) {
            System.out.println("Operation Rejected: Book with ISBN " + isbn + " does not exist in the library.");
            return;
        }

        BorrowRecord newRecord = new BorrowRecord(targetBook, member);

        if (targetBook.numOfCopyBook > 0) {
            targetBook.numOfCopyBook--; 
            activeRecords.add(newRecord); 
            System.out.println("Success: Book (ISBN: " + isbn + ") delivered directly from shelves to Member " + member.id + ".");
        } else {
            System.out.println("Notice: Book is out of stock. Placing Member " + member.id + " into the waiting queue...");
            waitingQueue.enqueue(newRecord); 
        }
    }

    public void returnBook(int memberId, int isbn) {
        boolean success = ReturnBorrowsForMember(memberId, isbn);
        
        if (!success) {
            System.out.println("Error: No active borrow record found for this book under this Member ID.");
            return;
        }

        System.out.println("Return registered successfully for Member: " + memberId);

        BorrowRecord nextStudent = null;
        int targetIndex = -1;

        for (int i = 0; i < waitingQueue.borrowRecords.size(); i++) {
            if (waitingQueue.borrowRecords.get(i).book.isbn == isbn) {
                targetIndex = i;
                break;
            }
        }

        if (targetIndex != -1) {
            nextStudent = waitingQueue.borrowRecords.get(targetIndex);
            
            waitingQueue.borrowRecords.set(targetIndex, waitingQueue.borrowRecords.get(waitingQueue.borrowRecords.size() - 1));
            waitingQueue.borrowRecords.remove(waitingQueue.borrowRecords.size() - 1);
            if (!waitingQueue.borrowRecords.isEmpty()) {
                waitingQueue.max_haep(waitingQueue.borrowRecords, 0);
            }

            activeRecords.add(nextStudent); 
            System.out.println("🔥 Optimization Action: Book passed directly from the leaving member to the waiting member: " 
                               + nextStudent.member.id + ". Shelf stock remains 0.");
        } else {
            Book mainBook = bookTree.search(isbn);
            if (mainBook != null) {
                mainBook.numOfCopyBook++; 
            }
            System.out.println("The book copy has been successfully returned to shelves. AVL stock increased by 1.");
        }
    }
boolean update (int memberid , int isbn, LocalDate returnDate){
    for(BorrowRecord record : activeRecords){
        if(record.member.id == memberid && record.book.isbn == isbn && !record.isReturned){
            record.returnDate = returnDate;
            return true;
        }
    }
    return false;
}
int physicalStock = bookTree.avilbalecopy(bookTree.rootOfbook);
int uniqueTitles = bookTree.totalbook(bookTree.rootOfbook);

{
System.out.println("Total Unique Titles in Library: " + uniqueTitles);
System.out.println("Total Physical Copies Available: " + physicalStock);}


}
