// import java.time.LocalDate;
// import java.util.Scanner;

// public class Main {
//     public static void main(String[] args) {
//         systemOfLibrary librarySystem = new systemOfLibrary();
//         Scanner scanner = new Scanner(System.in);

//         Author authorAhmad = new Author("Ahmad Khaled", 0);
//         Author authorOmar = new Author("Omar Fayed", 0);
//         librarySystem.bookTree.insertBook(new Book(101, "Java Programming", authorAhmad, 400, 2, "2024"));
//         librarySystem.bookTree.insertBook(new Book(102, "Data Structures", authorOmar, 550, 0, "2025"));

//         while (true) {
//             System.out.println("\n📱 ============================================= 📱");
//             System.out.println("            LIBRARY MOBILE APP - DASHBOARD        ");
//             System.out.println(" 📱 ============================================= 📱");
//             System.out.println("  1. 📚 Add a New Book (AVL Insert)");
//             System.out.println("  2. 🔍 Search for a Book (AVL Search)");
//             System.out.println("  3. ⚙️ Modify Book Stock Copies (searchByISBN)");
//             System.out.println("  4. 🗑️ Delete a Book (AVL Delete)");
//             System.out.println("  5. 👤 Register a New Borrower (Borrow Book & Notify)");
//             System.out.println("  6. 🔎 Search for a Borrower (Active Check)");
//             System.out.println("  7. 🔄 Update Borrower Record Data (Extend / Return)");
//             System.out.println("  8. 📊 Advanced Analytical Dashboard Reports");
//             System.out.println("  9. ⏳ View Waiting List Queue (Max-Heap Display)");
//             System.out.println("  10. 🚫 Shutdown Application");
//             System.out.println(" 📱 ============================================= 📱");
//             System.out.print("👉 Tap an option (1-10): ");
            
//             int choice = scanner.nextInt();
//             if (choice == 10) {
//                 System.out.println("\nClosing Mobile App session... Goodbye! 🛑");
//                 break;
//             }

//             switch (choice) {
//                 case 1:
//                     System.out.println("\n(Screen: Add New Book)");
//                     System.out.print("Enter Book ISBN: ");
//                     int isbn = scanner.nextInt();
//                     scanner.nextLine(); 
//                     System.out.print("Enter Book Title: ");
//                     String title = scanner.nextLine();
//                     System.out.print("Enter Author Name: ");
//                     String authName = scanner.nextLine();
//                     System.out.print("Enter Number of Pages: ");
//                     int pages = scanner.nextInt();
//                     System.out.print("Enter Initial Stock Copies: ");
//                     int copies = scanner.nextInt();
//                     scanner.nextLine(); 
//                     System.out.print("Enter Publish Year: ");
//                     String pubYear = scanner.nextLine();

//                     Author authorObj = new Author(authName, 0);
//                     librarySystem.bookTree.insertBook(new Book(isbn, title, authorObj, pages, copies, pubYear));
//                     System.out.println("✅ Success: Book uploaded to cloud database.");
//                     break;

//                 case 2:
//                     System.out.println("\n🔍 (Screen: Search for a Book)");
//                     System.out.print("Enter Book ISBN to find: ");
//                     int fIsbn = scanner.nextInt();
//                     Book foundB = librarySystem.bookTree.search(fIsbn);
//                     if (foundB != null) {
//                         System.out.println("📖 Book Found: " + foundB.nameOfbook + " | Available Copies: " + foundB.numOfCopyBook);
//                     } else {
//                         System.out.println("❌ Error: Book does not exist.");
//                     }
//                     break;
//                               case 3: // 3. تعديل نسخ كتاب (زيادة ذكية أو نقصان آمن)
//                     System.out.println("\n⚙️ [Screen: Modify Book Copies]");
//                     System.out.print("Enter Book ISBN: ");
//                     int mIsbn = scanner.nextInt();
//                     System.out.print("Enter Amount of Copies: ");
//                     int modAmt = scanner.nextInt();
//                     System.out.print("Select Mode (1 for Addition / 2 for Deduction): ");
//                     int modeSelected = scanner.nextInt();
                    
//                     // استدعاء الدالة المركزية الشاملة للصلاحيتين معاً
//                     librarySystem.modifyBookCopies(mIsbn, modAmt, modeSelected);
//                     break;


//                 case 4:
//                     System.out.println("\n🗑️ (Screen: Delete a Book)");
//                     System.out.print("Enter Book ISBN to permanently remove: ");
//                     int dIsbn = scanner.nextInt();
//                     Book bDel = librarySystem.bookTree.search(dIsbn);
//                     if (bDel != null) {
//                         librarySystem.bookTree.rootOfbook = librarySystem.bookTree.delete(librarySystem.bookTree.rootOfbook, bDel);
//                         System.out.println("✅ Success: Book wiped out from AVL Tree.");
//                     } else {
//                         System.out.println("❌ Error: Book not found.");
//                     }
//                     break;

//                 case 5:
//                     System.out.println("\n👤 (Screen: Register New Borrower Transaction)");
//                     System.out.print("Enter Student ID: ");
//                     int sid = scanner.nextInt();
//                     scanner.nextLine(); 
//                     System.out.print("Enter Student Name: ");
//                     String sname = scanner.nextLine();
//                     System.out.print("Enter Academic Year (1-4): ");
//                     int syear = scanner.nextInt();
//                     System.out.print("Enter Book ISBN to request: ");
//                     int bisbn = scanner.nextInt();
//                     scanner.nextLine(); 
//                     System.out.print("Enter Student Status: ");
//                     String sstatus = scanner.nextLine();
//                     System.out.print("Enter Student Age: ");
//                     int sage = scanner.nextInt();
//                     scanner.nextLine(); 
//                     System.out.print("Enter Student Nationality: ");
//                     String snat = scanner.nextLine();

//                     // ⚡ الفحص التفاعلي الجديد لخدمة الإشعارات الذكية
//                     boolean wantSMS = false;
//                     Book checkStockBook = librarySystem.bookTree.search(bisbn);
//                     if (checkStockBook != null && checkStockBook.numOfCopyBook == 0) {
//                         System.out.print("🔔 Notice: Book is out of stock! Would you like to subscribe to SMS Notifications when it becomes available? (Y/N): ");
//                         String ans = scanner.next();
//                         if (ans.equalsIgnoreCase("Y")) {
//                             wantSMS = true;
//                             System.out.println("📲 [Subscribed]: You will receive an SMS alert immediately upon return.");
//                         }
//                     }

//                     Member mObj = new Member(sid, sname, syear, sstatus, sage, snat);
//                     librarySystem.borrowBook(mObj, bisbn, wantSMS); // تمرير خيار الطالب للدالة
//                     break;

//                 case 6:
//                     System.out.println("\n🔎 (Screen: Search for a Borrower Account)");
//                     System.out.print("Enter Student ID: ");
//                     int checkSid = scanner.nextInt();
//                     int activeCount = librarySystem.countCurrentBorrowsForMember(checkSid);
//                     System.out.println("📊 Account Status: Student ID " + checkSid + " currently holds (" + activeCount + ") active books.");
//                     break;

//                 case 7:
//                     System.out.println("\n🔄 (Screen: Update Borrower Records)");
//                     System.out.println("  1. Extend Book Due Date (Req 3)");
//                     System.out.println("  2. Check-in / Return a Borrowed Book (Hand-to-Hand Pass)");
//                     System.out.print("Select sub-action (1-2): ");
//                     int subChoice = scanner.nextInt();
                    
//                     if (subChoice == 1) {
//                         System.out.print("Enter Student ID: ");
//                         int usid = scanner.nextInt();
//                         System.out.print("Enter Book ISBN: ");
//                         int uisbn = scanner.nextInt();
//                         System.out.print("Enter Extension Days: ");
//                         int extDays = scanner.nextInt();
//                         LocalDate extDate = LocalDate.now().plusDays(14 + extDays);
//                         if (librarySystem.update(usid, uisbn, extDate)) System.out.println("✅ Success: Deadline pushed to " + extDate);
//                         else System.out.println("❌ Failed: Transaction not found.");
//                     } else if (subChoice == 2) {
//                         System.out.print("Enter Student ID: ");
//                         int rsid = scanner.nextInt();
//                         System.out.print("Enter Book ISBN to Return: ");
//                         int ribsn = scanner.nextInt();
//                         librarySystem.returnBook(rsid, ribsn);
//                     }
//                     break;

//                 case 8:
//                     System.out.println("\n================ 📊 BUSINESS INTELLIGENCE REPORT ================");
//                     librarySystem.printInventoryReport();
//                     librarySystem.bookTree.calculateMostBorrowedBook();
//                     if (librarySystem.bookTree.maxBorrowedNode != null) 
//                                             // تابع لـ case 8
//                     if (librarySystem.bookTree.maxBorrowedNode != null) {
//                         System.out.println("-> Top Requested Material: " + librarySystem.bookTree.maxBorrowedNode.data.nameOfbook + " (" + librarySystem.bookTree.maxBorrowedNode.data.borrowcount + " times)");
//                     }
//                     librarySystem.bookTree.printMostReadAuthor();
//                     System.out.println("==================================================================");
//                     break;

//                 case 9: // 9. طباعة قائمة المنتظرين (الـ Heap البصري)
//                     System.out.println("\n⏳ (Screen: Priority Waiting List Queue - Max-Heap)");
//                     librarySystem.waitingQueue.printBorrowRecords();
//                     break;

//                 default:
//                     System.out.println("⚠️ Invalid application screen index.");
//             } 
//         } 
        
//         scanner.close(); 
//     } 
// }

