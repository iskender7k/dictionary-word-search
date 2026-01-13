package Q1;
//-----------------------------------------------------
//Title: Ternary Search Trie class
//Description: applies the Ternary Search Trie to a list of strings
//-----------------------------------------------------
public class TernarySearchTrie {

    private Node root; //trie root

    private static class Node {
        char c; //character at node
        Node left, mid, right; ///smaller, equal and bigger
        boolean isWord; //marker for the end of the word
    }

    public TernarySearchTrie() {
        root = null; //empty trie
    }

    public void insert(String word) { //add word to the trie
        if (word == null) return; //null
        if (word.length() == 0) return; //empty
        root = insert(root, word, 0); //recursive insert
    }

    public boolean search(String word) { //returns true if the word exists in the trie
        if (word == null) return false; //null
        if (word.length() == 0) return false; //empty

        Node x = get(root, word, 0); //locate final node
        return x != null && x.isWord; //full word must be marked
    }

    private Node get(Node x, String word, int d) {
        if (x == null) return null; //miss

        char c = word.charAt(d); //current character

        if (c < x.c) {
            return get(x.left, word, d); //go left
        } else if (c > x.c) {
            return get(x.right, word, d); //go right
        } else {
            if (d == word.length() - 1) return x; //last char
            return get(x.mid, word, d + 1); //go mid
        }
    }

    private Node insert(Node x, String word, int d) {
        char c = word.charAt(d); //current character

        if (x == null) {
            x = new Node(); //create node
            x.c = c; //assign charahcter
        }

        if (c < x.c) {
            x.left = insert(x.left, word, d); //insert left 
        } else if (c > x.c) {
            x.right = insert(x.right, word, d); //insert right
        } else {
            if (d == word.length() - 1) {
                x.isWord = true; //mark the end of the word
            } else {
                x.mid = insert(x.mid, word, d + 1); //next char
            }
        }

        return x; //return subtree root
    }
}
