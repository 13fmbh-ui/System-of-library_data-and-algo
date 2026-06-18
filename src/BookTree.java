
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

    Node rightRatate(Node node) {

        Node newnode = node.left;
        Node temp = newnode.right;
        newnode.right = node;
        node.left = temp;
        node.high = Math.max(getHigh(node.left), getHigh(node.right)) + 1;
        newnode.high = Math.max(getHigh(newnode.left), getHigh(newnode.right)) + 1;
        return newnode;

    }

    Node leftRatate(Node node) {
        Node newNode = node.right;
        Node temp = newNode.left;
        newNode.left = node;
        node.right = temp;
        node.high = Math.max(getHigh(node.left), getHigh(node.right)) + 1;
        newNode.high = Math.max(getHigh(newNode.left), getHigh(newNode.right)) + 1;

        return newNode;
    }
    Node AddtionNode(Node node,Book data){
if(rootOfbook==null){
return new Node(data);
}
if(node.data.isbn<data.isbn)
{
    return node=AddtionNode(node.left, data);
}
if(node.data.isbn>data.isbn)
{
   return  node=AddtionNode(node.right, data);
}
else{ return null;}
    }
}
