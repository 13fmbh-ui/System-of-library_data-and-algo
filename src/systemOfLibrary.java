
import java.time.LocalDate;
import java.util.ArrayList;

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

    public boolean update(int memberid, int isbn, LocalDate returnDate) {
        for (BorrowRecord record : activeRecords) {
            if (record.member.id == memberid && record.book.isbn == isbn && !record.isReturned) {
                record.returnDate = returnDate;
                return true;
            }
        }
        return false;
    }

    // ⬇️ التحديث: أضفنا متغير boolean notify لمعرفة خيار الطالب
    public void borrowBook(Member member, int isbn, boolean notify) {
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
        newRecord.wantsNotification = notify; // تثبيت القرار في ورقة السجل

        if (targetBook.numOfCopyBook > 0) {
            targetBook.borrowcount++;
            targetBook.numOfCopyBook--;
            activeRecords.add(newRecord);
            System.out.println("Success: Book (ISBN: " + isbn + ") delivered directly from shelves to Member " + member.id + ".");
        } else {
            System.out.println("Notice: Book is out of stock. Placing Member " + member.id + " into the waiting queue...");
            waitingQueue.enqueue(newRecord);
        }
    }

    // ⬇️ التحديث: دالة الإرجاع أصبحت تفحص وترسل الإشعار فوراً عند السحب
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
            System.out.println("🔥 Optimization Action: Book passed directly from the leaving member to the waiting member: " + nextStudent.member.id + ". Shelf stock remains 0.");

            // ⚡ السحر الهندسي الجديد: فحص الرغبة وإطلاق رسالة الجوال الذكية
            if (nextStudent.wantsNotification) {
                System.out.println("\n📲 [💬 AUTOMATED SMS NOTIFICATION SENT]");
                System.out.println("   To: " + nextStudent.member.name + " (ID: " + nextStudent.member.id + ")");
                System.out.println("   Message: Hello! The book '" + nextStudent.book.nameOfbook + "' (ISBN: " + isbn + ") you were waiting for is now available! Please visit the front desk to pick it up. 📚✨\n");
            }
        } else {
            Book mainBook = bookTree.search(isbn);
            if (mainBook != null) {
                mainBook.numOfCopyBook++;
            }
            System.out.println("The book copy has been successfully returned to shelves. AVL stock increased by 1.");
        }
    }

    public void printInventoryReport() {
        int physicalStock = bookTree.avilbalecopy(bookTree.rootOfbook);
        int uniqueTitles = bookTree.totalbook(bookTree.rootOfbook);
        System.out.println("=== Library Inventory Stock Report ===");
        System.out.println("Total Unique Titles in Library: " + uniqueTitles);
        System.out.println("Total Physical Copies Available: " + physicalStock);
        System.out.println("======================================");
    }
 
public void modifyBookCopies(int isbn, int amt, int mode) {
    Book targetBook = bookTree.search(isbn);
    if (targetBook == null) {
        System.out.println("❌ Error: Book with ISBN " + isbn + " does not exist in our library repository.");
        return;
    }

    // ----------------------------------------------------
    // ⚡ الحالة الأولى (mode == 1): الزيادة الذكية والتوزيع التلقائي على الـ Heap
    // ----------------------------------------------------
    if (mode == 1) {
        System.out.println("\n📦 [Processing Supply]: Injecting " + amt + " new copies for '" + targetBook.nameOfbook + "'...");
        
        while (amt > 0) {
            int targetIndex = -1;

            // البحث في طابور الهيب عن أول طالب ينتظر هذا الـ isbn بالتحديد
            for (int i = 0; i < waitingQueue.borrowRecords.size(); i++) {
                if (waitingQueue.borrowRecords.get(i).book.isbn == isbn) {
                    targetIndex = i;
                    break; 
                }
            }

            // إذا فرغ الطابور من المنتظرين لهذا الكتاب، نكسر الحلقة
            if (targetIndex == -1) {
                break;
            }

            // سحب الطالب الأعلى أولوية وتصحيح الهيب
            BorrowRecord nextStudent = waitingQueue.borrowRecords.get(targetIndex);
            waitingQueue.borrowRecords.set(targetIndex, waitingQueue.borrowRecords.get(waitingQueue.borrowRecords.size() - 1));
            waitingQueue.borrowRecords.remove(waitingQueue.borrowRecords.size() - 1);
            if (!waitingQueue.borrowRecords.isEmpty()) {
                waitingQueue.max_haep(waitingQueue.borrowRecords, 0);
            }

            // تمرير الكتاب "من يد ليد" وتفعيل السجل وتحديث العداد
            nextStudent.book.borrowcount++; 
            activeRecords.add(nextStudent);
            amt--; // اقتطاع نسخة من الشحنة الواردة

            System.out.println("🔥 Supply Optimization: 1 new copy passed directly to waiting Member: " 
                               + nextStudent.member.id + " (" + nextStudent.member.name + "). Remaining supply: " + amt);

            if (nextStudent.wantsNotification) {
                System.out.println("   📲 [💬 AUTOMATED SMS SENT] Hello " + nextStudent.member.name + "! Your waiting book is ready for pick up! ✨");
            }
        }

        // تخزين الفائض في الشجرة على الرفوف
        if (amt > 0) {
            targetBook.numOfCopyBook += amt;
            System.out.println("✅ Success: Remaining " + amt + " copies safely added to AVL Tree shelves.");
        } else {
            System.out.println("✅ Success: All incoming copies were fully absorbed by the waiting queue.");
        }
    } 
    // ----------------------------------------------------
    // ⚡ الحالة الثانية (mode == 2): النقصان اليدوي الآمن من الرفوف (AVL Shelf Deduction)
    // ----------------------------------------------------
    else if (mode == 2) {
        System.out.println("\n⚙️ [Processing Deduction]: Attempting to remove " + amt + " copies from shelves...");
        if (targetBook.numOfCopyBook >= amt) {
            targetBook.numOfCopyBook -= amt; // الخصم من الشجرة مباشرة
            System.out.println("✅ Success: Safely removed " + amt + " copies from AVL Tree shelves. Current stock left: " + targetBook.numOfCopyBook);
        } else {
            System.out.println("❌ Failed: Operation rejected! Insufficient stock on shelves. Available to remove: " + targetBook.numOfCopyBook);
        }
    }
}


}
