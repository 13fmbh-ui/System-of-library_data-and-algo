
import java.util.ArrayList;

// Req 1: Core Balanced Data Structure - AVL Tree for managing Books
public class BookTree {

    Node rootOfbook;
    Node maxBorrowedNode = null;

    // Helper function to get node height safely
    // Time Complexity: O(1)
    int getHigh(Node node) {
        if (node == null) {
            return 0;
        }
        return node.high;
    }

    // Helper function to get the balance factor of an AVL node
    // Time Complexity: O(1)
    int getBalance(Node node) {
        if (node == null) {
            return 0;
        }
        return getHigh(node.left) - getHigh(node.right);
    }

    // Single Right Rotation to fix Left-Left heavy imbalance
    // Time Complexity: O(1)
    Node rightRotate(Node node) {
        Node newnode = node.left;
        Node temp = newnode.right;
        newnode.right = node;
        node.left = temp;
        node.high = Math.max(getHigh(node.left), getHigh(node.right)) + 1;
        newnode.high = Math.max(getHigh(newnode.left), getHigh(newnode.right)) + 1;
        return newnode;
    }

    // Single Left Rotation to fix Right-Right heavy imbalance
    // Time Complexity: O(1)
    Node leftRotate(Node node) {
        Node newNode = node.right;
        Node temp = newNode.left;
        newNode.left = node;
        node.right = temp;
        node.high = Math.max(getHigh(node.left), getHigh(node.right)) + 1;
        newNode.high = Math.max(getHigh(newNode.left), getHigh(newNode.right)) + 1;
        return newNode;
    }

    // Req 1: Balanced Insertion of a Book into the AVL Tree
    // Time Complexity: O(log N) due to height-balanced binary search traversal
    Node insert(Node node, Book data) {
        if (node == null) {
            return new Node(data);
        }
        if (data.isbn < node.data.isbn) {
            node.left = insert(node.left, data); 
        }else if (data.isbn > node.data.isbn) {
            node.right = insert(node.right, data); 
        }else {
            return node;
        }

        node.high = 1 + Math.max(getHigh(node.left), getHigh(node.right));

        int balance = getBalance(node);

        if (balance > 1 && data.isbn < node.left.data.isbn) {
            return rightRotate(node);
        }

        if (balance < -1 && data.isbn > node.right.data.isbn) {
            return leftRotate(node);
        }

        if (balance > 1 && data.isbn > node.left.data.isbn) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        if (balance < -1 && data.isbn < node.right.data.isbn) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    // Req 1: Displaying the entire library books catalog (In-Order)
    // Time Complexity: O(N)
    void printTree() {
        if (rootOfbook == null) {
            System.out.println("The tree is empty");
        } else {
            traverseAndPrint(rootOfbook);
        }
    }

    private void traverseAndPrint(Node node) {
        if (node == null) {
            return;
        }
        traverseAndPrint(node.left);
        System.out.println("Node ISBN: " + node.data.isbn + " | Title: " + node.data.nameOfbook);
        traverseAndPrint(node.right);
    }

    // Helper function to find the successor node (smallest element in the right subtree)
    // Time Complexity: O(log N)
    public Book minElement(Node root) {
        if (root.left != null) {
            return minElement(root.left); 
        }else {
            return root.data;
        }
    }

    // Req 1: Balanced Deletion of a Book from the AVL Tree
    // Time Complexity: O(log N)
    public Node delete(Node root, Book data) {
        if (root == null) {
            return null;
        }
        if (data.isbn < root.data.isbn) {
            root.left = delete(root.left, data); 
        }else if (data.isbn > root.data.isbn) {
            root.right = delete(root.right, data); 
        }else {
            if (root.left == null && root.right == null) {
                return null; 
            }else if (root.left == null) {
                return root.right; 
            }else if (root.right == null) {
                return root.left; 
            }else {
                Book node = minElement(root.right);
                root.data = node;
                root.right = delete(root.right, node);
            }
        }
        root.high = 1 + Math.max(getHigh(root.left), getHigh(root.right));
        int balance = getBalance(root);

        if (balance > 1 && getBalance(root.left) >= 0) {
            return rightRotate(root);
        }
        if (balance > 1 && getBalance(root.left) < 0) {
            root.left = leftRotate(root.left);
            return rightRotate(root);
        }
        if (balance < -1 && getBalance(root.right) <= 0) {
            return leftRotate(root);
        }
        if (balance < -1 && getBalance(root.right) > 0) {
            root.right = rightRotate(root.right);
            return leftRotate(root);
        }
        return root;
    }

    // Req 2: Searching for a book by its key (ISBN)
    // Time Complexity: O(log N)
    Book search(int isbn) {
        if (rootOfbook == null) {
            return null;
        }

        Node current = rootOfbook;
        while (current != null) {
            if (isbn == current.data.isbn) {
                return current.data;
            } else if (isbn < current.data.isbn) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return null;
    }

    // Req 2: Validation search and automatic inventory stock processing
    // Time Complexity: O(log N)
    boolean searchByISBN(Book book, int copy, boolean isautomation) {
        if (book == null) {
            return false;
        }

        Book foundBook = search(book.isbn);
        if (foundBook != null) {
            if (isautomation) {
                foundBook.numOfCopyBook += copy;
                return true;
            } else {
                if (foundBook.numOfCopyBook >= copy) {
                    foundBook.numOfCopyBook -= copy;
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    // Req 6: Analytical query calculating total physical copies in the library
    // Time Complexity: O(N) because it must aggregate values from all cells
    int avilbalecopy(Node rootOfbook) {
        if (rootOfbook == null) {
            return 0; 
        }else {
            return rootOfbook.data.numOfCopyBook + avilbalecopy(rootOfbook.left) + avilbalecopy(rootOfbook.right);
        }
    }

    // Req 6: Analytical query calculating unique book titles available
    // Time Complexity: O(N)
    int totalbook(Node rootOfbook) {
        if (rootOfbook == null) {
            return 0; 
        }else {
            return 1 + totalbook(rootOfbook.left) + totalbook(rootOfbook.right);
        }
    }

    // Req 6: Method 1 (Divide and Conquer) to find the most borrowed book entity
    // Time Complexity: O(N)
    public Node findMaxBorrowBook(Node node) {
        if (node == null) {
            return null;
        }
        Node leftMax = findMaxBorrowBook(node.left);
        Node rightMax = findMaxBorrowBook(node.right);
        Node largestNode = node;

        if (leftMax != null && leftMax.data.borrowcount > largestNode.data.borrowcount) {
            largestNode = leftMax;
        }
        if (rightMax != null && rightMax.data.borrowcount > largestNode.data.borrowcount) {
            largestNode = rightMax;
        }
        return largestNode;
    }

    // Req 6: Method 2 (Global Tracking) to find the most borrowed book entity
    // Time Complexity: O(N)
    public void calculateMostBorrowedBook() {
        maxBorrowedNode = null;
        traverseAndFindMax(rootOfbook);
    }

    private void traverseAndFindMax(Node node) {
        if (node == null) {
            return;
        }
        if (maxBorrowedNode == null || node.data.borrowcount > maxBorrowedNode.data.borrowcount) {
            maxBorrowedNode = node;
        }
        traverseAndFindMax(node.left);
        traverseAndFindMax(node.right);
    }

    // Req 6: Analytics report computing the most popular read author (External File Integration)
    // Time Complexity: O(N * M) where N is tree size and M is unique authors count
    public void printMostReadAuthor() {
        ArrayList<Author> authorList = new ArrayList<>();
        collectAuthorData(rootOfbook, authorList);

        if (authorList.isEmpty()) {
            System.out.println("No authors found or books borrowed yet.");
            return;
        }
        Author bestAuthor = authorList.get(0);

        for (Author current : authorList) {
            if (current.totalBorrows > bestAuthor.totalBorrows) {
                bestAuthor = current;
            }
        }

        System.out.println("=== Most Read Author Report ===");
        System.out.println("Author Name: " + bestAuthor.authorName);
        System.out.println("Total Accumulative Borrows: " + bestAuthor.totalBorrows + " times.");
        System.out.println("===============================");
    }

    private void collectAuthorData(Node node, ArrayList<Author> authorList) {
        if (node == null) {
            return;
        }

        // Fixed variable pointer to match the Book class schema safely
        String currentAuthor = (node.data.authorofbook != null) ? node.data.authorofbook.authorName : null;
        int currentBorrows = node.data.borrowcount;

        boolean found = false;
        if (currentAuthor != null) {
            for (Author stats : authorList) {
                if (stats.authorName.equalsIgnoreCase(currentAuthor)) {
                    stats.totalBorrows += currentBorrows;
                    found = true;
                    break;
                }
            }
            if (!found) {
                authorList.add(new Author(currentAuthor, currentBorrows));
            }
        }
        collectAuthorData(node.left, authorList);
        collectAuthorData(node.right, authorList);
    }
public void insertBook(Book data) {
    this.rootOfbook = insert(this.rootOfbook, data);
}

}
