
public class Book {

    int isbn;
    int numOfpag;
    int numOfCopyBook;
    Author authorofbook;
    String nameOfbook, yearofpublish;
    Node n;

    public Book(int isbn) {
        this.isbn = isbn;
    }

 public void increaseCopies(int amount) {
        this.numOfCopyBook += amount;
    }

    public boolean decreaseCopies(int amount) {
        if (this.numOfCopyBook >= amount) {
            this.numOfCopyBook -= amount;
            return true; 
        }
        return false; 
    }
    
  

}
