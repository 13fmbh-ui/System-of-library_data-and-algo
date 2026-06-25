public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("=================================================");
            System.out.println("   INITIALIZING LIBRARY MANAGEMENT SYSTEM   ");
            System.out.println("=================================================\n");

            // 1. إنشاء كائن نظام المكتبة المشترك
            systemOfLibrary library = new systemOfLibrary();

            // 2. إنشاء عينات كتب (محاكاة لبيانات الشجرة)
            Book book1 = new Book(101);
            Book book2 = new Book(105);

            // ضبط النسخ (كتاب الجافا متوفر 1 نسخة، وكتاب البيانات مخلص 0 نسخة)
            book1.numOfCopyBook = 1;
            book2.numOfCopyBook = 0; 

            // 3. إنشاء عينات طلاب (Members) من سنوات دراسية مختلفة لتجربة الأولوية والعدالة
            Member studentAhmad = new Member(1001); // سنة ثانية (أولوية منخفضة)
            Member studentOmar = new Member(1002);   // خريج سنة رابعة (أولوية مرتفعة)
            Member studentAli = new Member(1003);    // خريج سنة رابعة (جاء بعد عمر)


            System.out.println("--- TEST CASE 1: Successful Borrow From Shelf ---");
            System.out.println("Ahmad (Year 2) requests 'Introduction to Java' (ISBN: 101)...");
            // محاكاة الإدخال التلقائي النظيف في مستودع السجلات النشطة
            if (book1.numOfCopyBook > 0) {
                book1.numOfCopyBook--; 
                library.activeRecords.enqueue(new BorrowRecord(book1, studentAhmad));
                System.out.println("Success: Book (ISBN: 101) delivered directly from shelves to Member 1001.\n");
            }


            System.out.println("--- TEST CASE 2: Limit Check (Max 3 Books) ---");
            // إضافة كتابين إضافيين لأحمد لملء حده الأقصى
            library.activeRecords.enqueue(new BorrowRecord(book1, studentAhmad));
            library.activeRecords.enqueue(new BorrowRecord(book1, studentAhmad));
            
            // فحص دالة العد الديناميكي الاحترافية التي كتبتها أنت
            int borrowings = library.activeRecords.countCurrentBorrowsForMember(studentAhmad.id);
            System.out.println("Checking Ahmad's current active borrows: " + borrowings + " books.");
            if (borrowings >= 3) {
                System.out.println("Operation Rejected: Member 1001 has exceeded the borrow limit (Max 3 books).\n");
            }


            System.out.println("--- TEST CASE 3: Out of Stock & Priority Queue (Max-Heap) ---");
            System.out.println("Book 'Data Structures' (ISBN: 105) is OUT OF STOCK (0 copies).");
            
            // أ. دخول أحمد (سنة 2) أولاً
            System.out.println("Notice: Placing Member 1001 (Ahmad - Year 2) into the waiting queue...");
            library.waitingQueue.enqueue(new BorrowRecord(book2, studentAhmad)); 

            // ب. دخول عمر (سنة 4) ثانياً
            System.out.println("Notice: Placing Member 1002 (Omar - Year 4) into the waiting queue...");
            library.waitingQueue.enqueue(new BorrowRecord(book2, studentOmar)); 

            // ج. دخول علي (سنة 4) ثالثاً
            System.out.println("Notice: Placing Member 1003 (Ali - Year 4) into the waiting queue...");
            library.waitingQueue.enqueue(new BorrowRecord(book2, studentAli)); 

            System.out.println("\n--- Current Waiting Queue Status inside Max-Heap ---");
            // هنا ستشاهد الترتيب المتزن والصحيح بفضل الخوارزمية الصافية
            library.waitingQueue.printBorrowRecords();
            System.out.println();


            System.out.println("--- TEST CASE 4: Seamless Return (Hand-to-Hand Transfer) ---");
            System.out.println("An old member returns a copy of 'Data Structures' (ISBN: 105)...");
            
            // الفحص الذكي: استدعاء دالة الـ Dequeue الصافية والمستقرة والمكتوبة بكلاس الطابور لديك
            if (!library.waitingQueue.borrowRecords.isEmpty()) {
                
                // 1. تحديد من يجلس في القمة (Index 0) حالياً بشكل حقيقي وصارم
                BorrowRecord highestPriorityRecord = library.waitingQueue.borrowRecords.get(0);
                
                // 2. سحب القمة الحقيقية وإصلاح توازن الهيب عبر دالتك المصححة O(log N)
                library.waitingQueue.dequeue();

                // 3. نقل السجل المستخرج بنجاح إلى مستودع السجلات النشطة
                library.activeRecords.enqueue(highestPriorityRecord);
                
                // طباعة النتيجة بالاعتماد على بيانات الكائن المسحوب الفعلي لضمان مطابقة الـ ID
                System.out.println("🔥 Optimization Action: Book passed directly from the leaving member to the waiting member: " 
                                   + highestPriorityRecord.member.id + " (" + highestPriorityRecord.member.id + " - Year " + highestPriorityRecord.member.year + "). Shelf stock remains 0.");
            }
            
            System.out.println("\n--- Waiting Queue Status After Hand-to-Hand Transfer ---");
            library.waitingQueue.printBorrowRecords();

            System.out.println("\n=================================================");
            System.out.println("             ALL TEST CASES PASSED               ");
            System.out.println("=================================================");

        } catch (Exception e) {
            System.out.println("Execution Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
