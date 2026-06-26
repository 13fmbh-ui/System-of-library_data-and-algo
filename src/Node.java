
public class Node {

    Node left, right;
    int high;
    Book data;

    public Node(Book data) {
        this.data = data;
        this.high = 1;
    }
}
