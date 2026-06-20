
import java.util.ArrayList;
import java.util.PriorityQueue;

public class System {

    ArrayList<BorrowRecord> arrayList = new ArrayList<>();
    BookTree bookTree = new BookTree();
      PriorityQueue<BorrowRecord> borrowRecords=new PriorityQueue<>();
      void addBorrowRecord(BorrowRecord record) {
        arrayList.add(record);
    }

    boolean searchBorrowRecord(Member member) {
        for (BorrowRecord record : arrayList) {
            if (record.member.equals(member)) {
                return true;
            }

        }
        return false;

    }
}
