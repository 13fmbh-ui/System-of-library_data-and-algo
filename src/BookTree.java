public class BookTree {

    Node rootOfbook;

    int getHigh(Node node) {
        if (node == null) {
            return 0;
        }
        return node.high;
    }

    int getBalance(Node node) {
        if (node == null) {
            return 0;
        }
        return getHigh(node.left) - getHigh(node.right);
    }

    // تصحيح الاسم الإملائي
    Node rightRotate(Node node) {
        Node newnode = node.left;
        Node temp = newnode.right;
        newnode.right = node;
        node.left = temp;
        node.high = Math.max(getHigh(node.left), getHigh(node.right)) + 1;
        newnode.high = Math.max(getHigh(newnode.left), getHigh(newnode.right)) + 1;
        return newnode;
    }

    // تصحيح الاسم الإملائي
    Node leftRotate(Node node) {
        Node newNode = node.right;
        Node temp = newNode.left;
        newNode.left = node;
        node.right = temp;
        node.high = Math.max(getHigh(node.left), getHigh(node.right)) + 1;
        newNode.high = Math.max(getHigh(newNode.left), getHigh(newNode.right)) + 1;
        return newNode;
    }

    Node insert(Node node, Book data) {
        if (node == null)
            return new Node(data); 
        if (data.isbn < node.data.isbn) 
            node.left = insert(node.left, data); 
        else if (data.isbn > node.data.isbn) 
            node.right = insert(node.right, data); 
        else 
            return node;

        node.high = 1 + Math.max(getHigh(node.left), getHigh(node.right)); 
        
        int balance = getBalance(node); 
        
        // 1. Left Left Case
        if (balance > 1 && data.isbn < node.left.data.isbn) 
            return rightRotate(node);
            
        // 2. Right Right Case
        if (balance < -1 && data.isbn > node.right.data.isbn) 
            return leftRotate(node); 
            
        // 3. Left Right Case (تم التصحيح هنا لاستدعاء leftRotate أولاً)
        if (balance > 1 && data.isbn > node.left.data.isbn) { 
            node.left = leftRotate(node.left); 
            return rightRotate(node); 
        } 
        
        // 4. Right Left Case (تم التصحيح هنا لاستدعاء rightRotate أولاً)
        if (balance < -1 && data.isbn < node.right.data.isbn) { 
            node.right = rightRotate(node.right); 
            return leftRotate(node); 
        } 
        return node;
    }

    // دالة مساعدة للطباعة تتأكد من الشجرة أولاً ثم تطبع بترتيب In-order
    void printTree() {
        if (rootOfbook == null) {
            System.out.println("The tree is empty");
        } else {
            traverseAndPrint(rootOfbook);
        }
    }

    private void traverseAndPrint(Node node) {
        if (node == null) return;
        traverseAndPrint(node.left);
        System.out.println("Node ISBN: " + node.data.isbn);
        traverseAndPrint(node.right);
    }
    public Book  minElement(Node root){ 
    if(root.left!=null) 
       
       return minElement(root.left);
    else 
       return root.data; 
    } 
    public Node delete (Node root,Book data){ 
        // if we don't find the val 
    if (root == null) 
       return null; 
     if(data.isbn < root.data.isbn) 
        root.left = delete(root.left,data); 
    else if(data.isbn> root.data.isbn) 
        root.right = delete(root.right,data); 
    else { 
            // if no children 
       if(root.left==null && root.right==null) 
          return null; 
            //if only one child 
        else if (root.left==null) 
           return root.right; 
        else if (root.right ==null) 
           return root.left; 
            //if two children 
         else { 
         Book node =minElement(root.right); 
         root.data = node; 
          root.right=delete(root.right,node); 
            } 
        } 
        root.high = 1 + Math.max(getHigh(root.left), getHigh(root.right)); 
        int balance =getBalance(root);
 if (balance>1&&getBalance(root.left)>= 0) { 
        return rightRotate(root); 
    } 
    //left-right rotation case 
    if (balance>1&& getBalance(root.left) < 0) { 
        root.left = leftRotate(root.left); 
        return rightRotate(root); 
    } 
    //left rotation case 
  if(balance<-1&&getBalance(root.right)<=0) { 
        return leftRotate(root); 
    } 
    //right-left rotation case 
  if(balance< -1&&getBalance(root.right) > 0) { 
        root.right = rightRotate(root.right); 
        return leftRotate(root); 
    } 
return root; 
  } 
boolean search(Book data){
    if(rootOfbook==null){
        return false;
    }
    Node current = rootOfbook;
    while(current!=null){
if(data.isbn==current.data.isbn){
    return true;
}
else if(data.isbn<current.data.isbn){
    current=current.left;
}
else{
    current=current.right;
}
    }
    return false;
}
boolean searchByISBN(Book book,int copy,boolean isautmaation){
if (book==null){
    return false;}
    else {
if(search(book)){
if(isautmaation){
     book.increaseCopies(copy);
     return true;
    
    }
    else {
        return book.decreaseCopies(copy);
    }


}
return false;
}


}
}

