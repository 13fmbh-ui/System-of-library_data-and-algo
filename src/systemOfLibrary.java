import java.time.LocalDate;
import java.util.ArrayList;
public class systemOfLibrary {

    BookTree bookTree;
    BorrowRecordQueue waitingQueue; 
    ArrayList<BorrowRecord> activeRecords; 
    // Constructor to set up the library structures in memory
    // Time Complexity: O(1)
    public systemOfLibrary() {
        this.bookTree = new BookTree();
        this.waitingQueue = new BorrowRecordQueue();
        this.activeRecords = new ArrayList<>(); 
    }

    // Helper Function: Dynamically checks how many active unreturned books a member has
    // Time Complexity: O(R) where R is the total number of records inside activeRecords
    public int countCurrentBorrowsForMember(int memberId) {
        int count = 0;
        for (BorrowRecord record : activeRecords) {
            if (record.member.id == memberId && !record.isReturned) {
                count++; 
            }
        }
        return count; 
    }

    // Helper Function: Processes the closing state of a transaction inside the ArrayList
    // Time Complexity: O(R) where R is the total number of records inside activeRecords
    public boolean ReturnBorrowsForMember(int memberId, int isbn) {
        for (BorrowRecord record : activeRecords) {
            if (record.member.id == memberId && record.book.isbn == isbn && !record.isReturned) {
                record.isReturned = true; 
                return true; 
            }
        }
        return false; 
    }

    // Req 2: Smart Borrow Function (Gatekeeper Validation)
    // Time Complexity: O(R + log N) where R is activeRecords scanning and log N is AVL search
    public void borrowBook(Member member, int isbn) {
        Book targetBook = bookTree.search(isbn); 
        
        // Gatekeeper Check: Dynamic validation mapping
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
            targetBook.borrowcount++; // Incrementing lifetime total borrows for analytics
            targetBook.numOfCopyBook--; // Decrement stock in the AVL Tree
            activeRecords.add(newRecord); 
            System.out.println("Success: Book (ISBN: " + isbn + ") delivered directly from shelves to Member " + member.id + ".");
        } else {
            System.out.println("Notice: Book is out of stock. Placing Member " + member.id + " into the waiting queue...");
            waitingQueue.enqueue(newRecord); // Place the request inside the Max-Heap queue based on priority
        }
    }

    // Req 2 & Return Optimization: Seamless Hand-to-Hand Book Transfer
    // Time Complexity: O(R + W + log N) where W is waiting queue scanning and log N is AVL update fallback
    public void returnBook(int memberId, int isbn) {
        boolean success = ReturnBorrowsForMember(memberId, isbn);
        
        if (!success) {
            System.out.println("Error: No active borrow record found for this book under this Member ID.");
            return;
        }

        System.out.println("Return registered successfully for Member: " + memberId);

        BorrowRecord nextStudent = null;
        int targetIndex = -1;

        // Scan the Max-Heap waiting queue for the first student waiting for this specific book
        for (int i = 0; i < waitingQueue.borrowRecords.size(); i++) {
            if (waitingQueue.borrowRecords.get(i).book.isbn == isbn) {
                targetIndex = i;
                break;
            }
        }

        if (targetIndex != -1) {
            // Found a waiting student! (Max-Heap ensures they are highest priority)
            nextStudent = waitingQueue.borrowRecords.get(targetIndex);
            
            // Remove the element from the queue and fix the Max-Heap properties
            waitingQueue.borrowRecords.set(targetIndex, waitingQueue.borrowRecords.get(waitingQueue.borrowRecords.size() - 1));
            waitingQueue.borrowRecords.remove(waitingQueue.borrowRecords.size() - 1);
            if (!waitingQueue.borrowRecords.isEmpty()) {
                waitingQueue.max_haep(waitingQueue.borrowRecords, 0);
            }

            nextStudent.book.borrowcount++; // Hand-to-hand step adds to lifetime popularity index
            activeRecords.add(nextStudent); 
            System.out.println("🔥 Optimization Action: Book passed directly from the leaving member to the waiting member: " 
                               + nextStudent.member.id + ". Shelf stock remains 0.");
        } else {
            // No one is waiting for this book. Safely return it to the AVL shelves
            Book mainBook = bookTree.search(isbn);
            if (mainBook != null) {
                mainBook.numOfCopyBook++; 
            }
            System.out.println("The book copy has been successfully returned to shelves. AVL stock increased by 1.");
        }
    }

    // Req 3: Update operation modifying a specific transaction attribute (Due Date Extension)
    // Time Complexity: O(R) where R is the size of activeRecords list
    boolean update(int memberid, int isbn, LocalDate returnDate) {
        for (BorrowRecord record : activeRecords) {
            if (record.member.id == memberid && record.book.isbn == isbn && !record.isReturned) {
                record.returnDate = returnDate;
                return true; // Match found and field updated successfully
            }
        }
        return false; // Record not found
    }

    // Req 6: Analytical report method capturing total volumes and unique materials
    // Time Complexity: O(N) where N is the total nodes inside the AVL tree
    public void printInventoryReport() {
        int physicalStock = bookTree.avilbalecopy(bookTree.rootOfbook);
        int uniqueTitles = bookTree.totalbook(bookTree.rootOfbook);

        System.out.println("=== Library Inventory Stock Report ===");
        System.out.println("Total Unique Titles in Library: " + uniqueTitles);
        System.out.println("Total Physical Copies Available: " + physicalStock);
        System.out.println("======================================");
    }
}
