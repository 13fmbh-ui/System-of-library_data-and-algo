
public class Book {

    int isbn;
    int numOfpag;
    int numOfCopyBook;
    Author authorofbook;
    String nameOfbook, yearofpublish;
    int borrowcount;

    public Book(int isbn, String nameOfbook, Author authorofbook, int numOfpag, int numOfCopyBook, String yearofpublish) {
        this.isbn = isbn;
        this.nameOfbook = nameOfbook;
        this.authorofbook = authorofbook;
        this.numOfpag = numOfpag;
        this.numOfCopyBook = numOfCopyBook;
        this.yearofpublish = yearofpublish;
        this.borrowcount = 0;
    }

    // public void increaseCopies(int amount) {
    //     this.numOfCopyBook += amount;
    // }

    // public boolean decreaseCopies(int amount) {
    //     if (this.numOfCopyBook >= amount) {
    //         this.numOfCopyBook -= amount;
    //         return true;

    //     }
    //     return false;
    // }
    
}
