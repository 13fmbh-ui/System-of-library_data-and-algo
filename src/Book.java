class Node{
int isbn;
int numOfpag;
int high;
Author authorofbook;
String nameOfbook,yearofpublish;
Node left,right ;

    public Node(Author authorofbook, int isbn, Node left, String nameOfbook, int numOfpag, Node right, String yearofpublish) {
        this.authorofbook = authorofbook;
        this.isbn = isbn;
        this.left = left;
        this.nameOfbook = nameOfbook;
        this.numOfpag = numOfpag;
        this.right = right;
        this.yearofpublish = yearofpublish;
    }


    
}
public class Book {
Node nodeofbook;


int getHigh(Node node){
    if(node==null){
        return 0;
    }
    return node.high;
}
int getBalance(Node node){
    if(node==null){
        return 0;
    }
    return getHigh(node.left)-getHigh(node.right);

}
Node rightRatate(Node node){

    Node newnode=node.left;
    Node temp=newnode.right;
    newnode.right=node;
    node.left=temp;
    node.high=Math.max(getHigh(node.left),getHigh(node.right))+1;
    newnode.high=Math.max(getHigh(newnode.left),getHigh(newnode.right))+1;
    return newnode;

}
Node leftRatate(Node node){
Node newNode=node.right;
Node temp=newNode.left;
newNode.left=node;
node.right=temp;
node.high=Math.max(getHigh(node.left),getHigh(node.right))+1;           
newNode.high=Math.max(getHigh(newNode.left),getHigh(newNode.right))+1;

    return newNode;
}
void AddBook(Node book){
if(nodeofbook==null){
    nodeofbook=book;
    return;
}
if(book.isbn<nodeofbook.isbn){
    nodeofbook=nodeofbook.left;
    AddBook(book);
}
if(book.isbn>nodeofbook.isbn){
    nodeofbook=nodeofbook.right;
    AddBook(book);
}
int balance=getBalance(nodeofbook); 



}