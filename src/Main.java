

public class Main {

public static void main(String[] args) {
    BookTree tree = new BookTree();

    Book b1 = new Book(101); 
    Book b2 = new Book(101);
    Book b3 = new Book(102);

    BorrowRecordQueue queue = new BorrowRecordQueue();
    queue.enqueue(new BorrowRecord(b3,new Member(11)));
     queue.enqueue(new BorrowRecord(b2,new Member(12)));
      queue.enqueue(new BorrowRecord(b1,new Member(11)));

       

    // queue.enqueue(new BorrowRecord(b1, new Member(2020)));
    // queue.enqueue(new BorrowRecord(b2, new Member(2021)));
    // queue.enqueue(new BorrowRecord(b3, new Member(2019)));
    queue.printBorrowRecords();


    // b3.increaseCopies(8);

//     tree.rootOfbook = tree.insert(tree.rootOfbook, b1);
//     tree.rootOfbook = tree.insert(tree.rootOfbook, b2);
//     tree.rootOfbook = tree.insert(tree.rootOfbook, b3);

// System.out.println(""+tree.searchByISBN(b3, 8, true)+b3.numOfCopyBook);
    // tree.printTree(); 

}

  

    // public static void main(String[] args) {
    //     try {
    //         // بيانات الكتاب الحقيقية
    //         String bookInfo = "ISBN: 101 | Title: AVL Tree Project | Copies: 5";
    //         String fileName = "book_qr.png";

    //         System.out.println("Downloading real QR Code from Google Servers...");
            
    //         // استدعاء دالة التوليد من الموقع الجديد
    //         QRManager.createQR(bookInfo, fileName);
            
    //         System.out.println("SUCCESS! Real QR Code downloaded as: " + fileName);

    //     } catch (Exception e) {
    //         System.out.println("Download failed: " + e.getMessage());
    //     }
    // }
}
