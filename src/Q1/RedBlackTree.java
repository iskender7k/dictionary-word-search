package Q1;
//-----------------------------------------------------
//Title: Red-black tree class
//Description: applies the red-black tree algorithm to a list of strings
//-----------------------------------------------------
public class RedBlackTree {

    private static final boolean RED = true; //red link
    private static final boolean BLACK = false; //black link

    private Node root; //tree root

    private static class Node {
        String key; //stored word
        Node left, right; //children
        boolean color; //link color from parent
        int size; //count for subtree node

        Node(String key, boolean color, int size) {
            this.key = key;
            this.color = color;
            this.size = size;
        }
    }

    public RedBlackTree() {
        root = null; //empty tree
    }

    public void insert(String word) { //add word to the tree
        if (word == null)
        	return; // or throw exception
        if (word.length() == 0)
        	return;

        root = insert(root, word); //insert and adjust balance
        root.color = BLACK; //root must be black
    }

    public boolean search(String word) { //returns true if word exists in the tree
        if (word == null)
        	return false; //not found

        Node x = root;
        while (x != null) {
            int cmp = word.compareTo(x.key); //compare
            if (cmp < 0)
            	x = x.left; //go left
            else if (cmp > 0)
            	x = x.right; //go right
            else return true; //match found
        }
        return false;
    }

    //helpers
    private Node insert(Node h, String key) {
        if (h == null)
        	return new Node(key, RED, 1); //new read leaf

        int cmp = key.compareTo(h.key); //bst direction
        if (cmp < 0) 
            h.left = insert(h.left, key); //insert left subtree
         else if (cmp > 0) 
            h.right = insert(h.right, key); //insert right subtree
         else {

        }

        // Fix right-leaning links and eliminate 4-nodes on the way up
        if (isRed(h.right) && !isRed(h.left)) h = rotateLeft(h);
        if (isRed(h.left) && isRed(h.left.left)) h = rotateRight(h);
        if (isRed(h.left) && isRed(h.right)) flipColors(h);

        h.size = 1 + size(h.left) + size(h.right); //adjust subtree
        return h; //balanced root
    }

    private boolean isRed(Node x) {
        return x != null && x.color == RED; //null treated as black
    }

    private int size(Node x) {
        return (x == null) ? 0 : x.size; //safe size
    }

    private Node rotateLeft(Node h) {
        Node x = h.right; //pivot
        h.right = x.left; //move right subtree
        x.left = h; //rotate

        x.color = h.color; //preserve link color from parent
        h.color = RED; //h is now red child

        x.size = h.size; //x takes old size
        h.size = 1 + size(h.left) + size(h.right); //fix size of h

        return x; //new subtree root
    }

    private Node rotateRight(Node h) { //same logic with rotateLeft
        Node x = h.left;
        h.left = x.right;
        x.right = h;

        x.color = h.color;
        h.color = RED;

        x.size = h.size;
        h.size = 1 + size(h.left) + size(h.right);

        return x;
    }

    private void flipColors(Node h) {
        h.color = !h.color; //toggle parent
        if (h.left != null)
        	h.left.color = !h.left.color; //toggle left child
        if (h.right != null)
        	h.right.color = !h.right.color; //toggle right child
    }
}
