
import java.util.ArrayList;

public class systemOfLibrary {

    ArrayList<BorrowRecord> arrayList = new ArrayList<>();
    BookTree bookTree = new BookTree();
    boolean searchBorrowRecord(Member member) {
        for (BorrowRecord record : arrayList) {
            if (record.member.equals(member)) {
                return true;
            }

        }
        return false;

    }
    
}
