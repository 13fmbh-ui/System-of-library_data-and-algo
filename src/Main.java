import java.time.LocalDate;
import java.util.Scanner;

// Req 1 to Req 8: Complete System Integration and Validation Testing Layer
// Time Complexity: Dynamic based on the user-selected operation sequences
public class Main {
    public static void main(String[] args) {
        systemOfLibrary librarySystem = new systemOfLibrary();
        Scanner scanner = new Scanner(System.in);

        // ضخ بيانات ابتدائية فورية في النظام لكي لا تجد المكتبة فارغة عند بدء التشغيل
        Author authorAhmad = new Author("Ahmad Khaled", 0);
        Author authorOmar = new Author("Omar Fayed", 0);
        
        // كتاب 101 متوفر بنسخة واحدة، كتاب 102 مخلص تماماً (0 نسخة) لتجربة قوائم الانتظار
        librarySystem.bookTree.insertBook(new Book(101, "Java Programming", authorAhmad, 400, 1, "2024"));
        librarySystem.bookTree.insertBook(new Book(102, "Data Structures", authorOmar, 550, 0, "2025"));

        System.out.println("=================================================");
        System.out.println("   INITIALIZING LIBRARY MANAGEMENT SYSTEM (AVL)  ");
        System.out.println("=================================================");

        while (true) {
            System.out.println("\n--- MAIN SYSTEM MENU (ALL REQUIREMENTS) ---");
            System.out.println("1. Add/Insert a New Book (Req 1 & Req 2: AVL Balanced Insert)");
            System.out.println("2. Delete/Remove a Book (Req 1 & Req 2: AVL Balanced Delete)");
            System.out.println("3. Search & Modify Stock Copies (Req 1 & Req 2: searchByISBN)");
            System.out.println("4. Request to Borrow a Book (Req 2 & Req 5: Gatekeeper Limits & Max-Heap)");
            System.out.println("5. Return a Book (Req 2 & Req 7: Hand-to-Hand Transfer Optimization)");
            System.out.println("6. Update/Extend Borrow Duration (Req 3: Modify Return Date)");
            System.out.println("7. Print Priority Waiting Queue Status (Req 4: Max-Heap Visualizer)");
            System.out.println("8. Print Advanced System Reports (Req 6: Deep Data Analytics)");
            System.out.println("9. Exit Library System");
            System.out.print("Enter your choice (1-9): ");
            
            int choice = scanner.nextInt();
            if (choice == 9) {
                System.out.println("\nExiting Terminal. System shutting down gracefully...");
                break;
            }

            switch (choice) {
                case 1: // Req 1 & 2: إضافة كتاب للشجرة وإعادة موازنتها تلقائياً
                    System.out.println("\n--- Add New Book (AVL Insert) ---");
                    System.out.print("Enter Book ISBN (Integer Key): ");
                    int isbn = scanner.nextInt();
                    scanner.nextLine(); // Clear buffer split
                    System.out.print("Enter Book Title: ");
                    String title = scanner.nextLine();
                    System.out.print("Enter Author Name: ");
                    String authName = scanner.nextLine();
                    System.out.print("Enter Number of Pages: ");
                    int pages = scanner.nextInt();
                    System.out.print("Enter Initial Stock Copies: ");
                    int copies = scanner.nextInt();
                    scanner.nextLine(); // Clear buffer
                    System.out.print("Enter Publish Year: ");
                    String pubYear = scanner.nextLine();

                    Author authorObj = new Author(authName, 0);
                    Book newBook = new Book(isbn, title, authorObj, pages, copies, pubYear);
                    
                    librarySystem.bookTree.insertBook(newBook);
                    System.out.println("[+] Success: Book inserted and AVL Tree height balanced safely.");
                    break;

                case 2: // Req 1 & 2: حذف كتاب من الشجرة موازنتها تلقائياً
                    System.out.println("\n--- Delete a Book (AVL Delete) ---");
                    System.out.print("Enter Book ISBN to Delete: ");
                    int delIsbn = scanner.nextInt();
                    
                    Book bookToDelete = librarySystem.bookTree.search(delIsbn);
                    if (bookToDelete != null) {
                        librarySystem.bookTree.rootOfbook = librarySystem.bookTree.delete(librarySystem.bookTree.rootOfbook, bookToDelete);
                        System.out.println("[+] Success: Book removed and AVL Tree re-balanced successfully.");
                    } else {
                        System.out.println("[!] Error: Book not found in the library catalog.");
                    }
                    break;

                case 3: // Req 1 & 2: دالة البحث المتقدمة وتعديل النسخ
                    System.out.println("\n--- Search & Modify Stock Copies ---");
                    System.out.print("Enter Book ISBN to Update: ");
                    int searchIsbn = scanner.nextInt();
                    System.out.print("Enter Number of Copies: ");
                    int modCopies = scanner.nextInt();
                    System.out.println("Select Mode: 1 for Addition (isautomation=true), 2 for Deduction (isautomation=false)");
                    int mode = scanner.nextInt();
                    
                    Book dummyBook = new Book(searchIsbn, "", null, 0, 0, "");
                    boolean isMod = librarySystem.bookTree.searchByISBN(dummyBook, modCopies, (mode == 1));
                    
                    if (isMod) {
                        System.out.println("[+] Success: Stock inventory quantities modified successfully inside AVL Node.");
                    } else {
                        System.out.println("[!] Failed: Book not found or deduction rejected due to insufficient stock.");
                    }
                    break;

                case 4: // Req 2 & 5: استعارة كتاب مع فحص القيود والـ Max-Heap
                    System.out.println("\n--- Request Book Borrowing (Gatekeeper Check) ---");
                    System.out.print("Enter Student ID: ");
                    int sid = scanner.nextInt();
                    scanner.nextLine(); // Clear buffer
                    System.out.print("Enter Student Name: ");
                    String sname = scanner.nextLine();
                    System.out.print("Enter Academic Year Seniority (1 to 4): ");
                    int syear = scanner.nextInt();
                    System.out.print("Enter Book ISBN to Borrow: ");
                    int bisbn = scanner.nextInt();
                    scanner.nextLine(); // Clear buffer
                    System.out.print("Enter Student Status: ");
                    String sstatus = scanner.nextLine();
                    System.out.print("Enter Student Age: ");
                    int sage = scanner.nextInt();
                    scanner.nextLine(); // Clear buffer
                    System.out.print("Enter Student Nationality: ");
                    String snat = scanner.nextLine();

                    Member memberObj = new Member(sid, sname, syear, sstatus, sage, snat);
                    // تنفيذ عملية الاستعارة مع فحص سقف الـ 3 كتب والنسخ
                    librarySystem.borrowBook(memberObj, bisbn);
                    break;

                case 5: // Req 2 & 7: إرجاع كتاب ديناميكياً والتمرير الفوري للمنتظرين
                    System.out.println("\n--- Return a Book (Hand-to-Hand Optimization) ---");
                    System.out.print("Enter Student ID: ");
                    int rsid = scanner.nextInt();
                    System.out.print("Enter Book ISBN to Return: ");
                    int ribsn = scanner.nextInt();
                    
                    // استدعاء دالة الإرجاع المركزية الذكية لتحديث البيانات بشكل ديناميكي
                    librarySystem.returnBook(rsid, ribsn);
                    break;

                case 6: // Req 3: تحديث وتمديد فترة الاستعارة (تاريخ الإرجاع المتوقع)
                    System.out.println("\n--- Req 3: Update Borrow Record Duration ---");
                    System.out.print("Enter Student ID: ");
                    int usid = scanner.nextInt();
                    System.out.print("Enter Book ISBN: ");
                    int uisbn = scanner.nextInt();
                    System.out.print("Enter Number of Days to Extend: ");
                    int extendedDays = scanner.nextInt();
                    
                    // تحديث التاريخ وزيادة الأيام منطقياً في الـ ArrayList
                    LocalDate newExtDate = LocalDate.now().plusDays(14 + extendedDays);
                    boolean isUpdated = librarySystem.update(usid, uisbn, newExtDate);
                    
                    if (isUpdated) {
                        System.out.println("[+] Success: Borrow record updated. New expiration set to: " + newExtDate);
                    } else {
                        System.out.println("[!] Failed: Match target not found or transaction completed.");
                    }
                    break;

                case 7: // Req 4: عرض طابور الانتظار للـ Max-Heap لمعاينة الأولوية
                    System.out.println("\n--- Req 4: Priority Queue Layout Visualizer ---");
                    librarySystem.waitingQueue.printBorrowRecords();
                    break;

                case 8: // Req 6: لوحة تحكم التحليلات الإحصائية المتقدمة والتقارير الـ 3
                    System.out.println("\n================ ANALYTICS DASHBOARD REPORT ================");
                    // أ. تقارير أعداد الشجرة الإجمالية
                    librarySystem.printInventoryReport();
                    
                    librarySystem.bookTree.calculateMostBorrowedBook();
                    if (librarySystem.bookTree.maxBorrowedNode != null) {
                        System.out.println("-> Most Popular Book Title: " + librarySystem.bookTree.maxBorrowedNode.data.nameOfbook + 
                                           " (Borrowed " + librarySystem.bookTree.maxBorrowedNode.data.borrowcount + " times)");
                    } else {
                        System.out.println("-> Most Popular Book Title: None");
                    }
                    
                    librarySystem.bookTree.printMostReadAuthor();
                    System.out.println("==============================================================");
                    break;

                default:
                    System.out.println("[!] Invalid choice index. Please input a number from 1 to 9.");
            } 
        } 
        
        scanner.close(); 
    } 
} 
