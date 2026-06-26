
import java.util.ArrayList;

// Req 1 & 2: Core Priority Queue Data Structure - Hand-built Max-Heap for student priority management
public class BorrowRecordQueue {

    ArrayList<BorrowRecord> borrowRecords = new ArrayList<>();
    int countofborrow; // Lifetime global sequence ticketing counter for fair ordering (FIFO on ties)

    // Helper Function: Gets the parent index of a given child node inside the array-based binary heap
    // Time Complexity: O(1)
    int getparent(int i) {
        return (i - 1) / 2;
    }

    // Req 2 / Heapification: Recursive down-heap balancing (Sink operation) to restore Max-Heap traits
    // Time Complexity: O(log W) where W is the total waiting students in the queue (Tree height path)
    void max_haep(ArrayList<BorrowRecord> records, int i) {
        int left = 2 * i + 1;
        int right = 2 * i + 2;
        int largest = i;

        // Verify left child (Academic Year seniority takes priority; if equal, smaller ticket counter wins)
        if (left < records.size()) {
            if (records.get(left).member.year > records.get(largest).member.year
                    || (records.get(left).member.year == records.get(largest).member.year
                    && records.get(left).queuecount < records.get(largest).queuecount)) {
                largest = left;
            }
        }

        // Verify right child (Academic Year seniority takes priority; if equal, smaller ticket counter wins)
        if (right < records.size()) {
            if (records.get(right).member.year > records.get(largest).member.year
                    || (records.get(right).member.year == records.get(largest).member.year
                    && records.get(right).queuecount < records.get(largest).queuecount)) {
                largest = right;
            }
        }

        // Swap and continue recursive sink down the tree branches if balance factor is violated
        if (largest != i) {
            BorrowRecord temp = records.get(i);
            records.set(i, records.get(largest));
            records.set(largest, temp);
            max_haep(records, largest);
        }
    }

    // Req 2: Dequeue operation pulling the highest priority element from the heap root (Index 0)
    // Time Complexity: O(log W) due to recursive max_haep restructuring call
    void dequeue() {
        if (borrowRecords.isEmpty()) {
            return;
        }
        int index = borrowRecords.size() - 1;

        // Replace the root element with the last child item to maintain structural integrity
        borrowRecords.set(0, borrowRecords.get(index));
        borrowRecords.remove(index); // Erase the duplicate last item in O(1)

        // Push the root child down until balance factor criteria are matched
        if (!borrowRecords.isEmpty()) {
            max_haep(borrowRecords, 0);
        }
    }

    // Req 2: Enqueue operation appending an item to the bottom and bubbling it up (Swim operation)
    // Time Complexity: O(log W) where W is tree path height traversal boundary
    void enqueue(BorrowRecord record) {
        borrowRecords.add(record);
        int i = borrowRecords.size() - 1;
        countofborrow++;
        record.queuecount = countofborrow; // Secure unique absolute timestamp ticket counter sequence

        // Bubble-up traversal routine verifying child against parent constraints
        while (i > 0 && (borrowRecords.get(getparent(i)).member.year < record.member.year
                || (borrowRecords.get(getparent(i)).member.year == record.member.year
                && borrowRecords.get(getparent(i)).queuecount > record.queuecount))) {

            BorrowRecord temp = borrowRecords.get(getparent(i));
            borrowRecords.set(getparent(i), borrowRecords.get(i));
            borrowRecords.set(i, temp);
            i = getparent(i); // Move index cursor up to the parent slot
        }
    }

    // Req 1: Prints the layout sequence inside the structural array list layer
    // Time Complexity: O(W)
    void printBorrowRecords() {
        for (BorrowRecord record : borrowRecords) {
            System.out.println("Book: " + record.book.isbn + ", Member Year: " + record.member.year + ", Order: " + record.queuecount);
        }
    }
}
