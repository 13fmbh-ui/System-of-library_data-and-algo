
import java.util.ArrayList;

public class BorrowRecordQueue {
ArrayList<BorrowRecord>borrowRecords=new ArrayList<>();
int countofborrow;
int getparent(int i){
    return (i-1)/2;
}
void max_haep(ArrayList<BorrowRecord> records,int i){
int left=2*i+1;
int right=2*i+2;
int largest=i;

if (left < records.size()) {
        if (records.get(left).member.year > records.get(largest).member.year || 
           (records.get(left).member.year == records.get(largest).member.year && 
            records.get(left).queuecount < records.get(largest).queuecount)) {
            
            largest = left; 
        }
    }

    if (right < records.size()) {
        if (records.get(right).member.year > records.get(largest).member.year || 
           (records.get(right).member.year == records.get(largest).member.year && 
            records.get(right).queuecount < records.get(largest).queuecount)) {
            
            largest = right; 
        }
    }

 if (largest!=i){
     BorrowRecord temp=records.get(i);
     records.set(i,records.get(largest));
     records.set(largest,temp);
     max_haep(records,largest);
 }  

}
void dequeue(){
    if(borrowRecords.isEmpty())return;
    int index=borrowRecords.size()-1;

    borrowRecords.set(0,borrowRecords.get(index));
borrowRecords.remove(index);
    if (!borrowRecords.isEmpty()) {
        max_haep(borrowRecords, 0);
    }

}
void enqueue(BorrowRecord record) {
   borrowRecords.add(record);
    int i=borrowRecords.size()-1;
    countofborrow++;
record.queuecount=countofborrow;

    while(i>0&&borrowRecords.get(getparent(i)).member.year<record.member.year||borrowRecords.get(getparent(i)).member.year==record.member.year&&borrowRecords.get(getparent(i)).queuecount>record.queuecount){
        BorrowRecord temp=borrowRecords.get(getparent(i));
        borrowRecords.set(getparent(i),borrowRecords.get(i));
        borrowRecords.set(i,temp);
        i=getparent(i);
    }
}
public int countCurrentBorrowsForMember(int memberId) {
    int count = 0;

    for (BorrowRecord record : borrowRecords) {
        if (record.member.id == memberId && record.isReturned == false) {
            count++; 
        }
    }

    return count; 
}
public boolean ReturnBorrowsForMember(int memberId, int isbn) {
    for (BorrowRecord record : borrowRecords) {
        if (record.member.id == memberId && record.book.isbn == isbn && record.isReturned == false) {
            record.isReturned = true; 
            return true; 
        }
    }
    return false; 

}

void printBorrowRecords() {
    for (BorrowRecord record : borrowRecords) {
        System.out.println("Book: " + record.book.isbn + ", Member: " + record.member.year + ", Borrow Date: " + record.borrowDate + ", Return Date: " + record.returnDate);
    }
}


}
