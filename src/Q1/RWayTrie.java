package Q1;
//-----------------------------------------------------
//Title: R way trie class
//Description: applies the R way Trie (with R=256) to a list of strings
//-----------------------------------------------------
public class RWayTrie {

    private static final int R = 256; //alphabet size

    private Node root; //trie root

    private static class Node {
        boolean isWord; //marker for the end of the word
        Node[] next; //children array

        Node() {
            isWord = false; //default
            next = new Node[R]; //find all links
        }
    }

    public RWayTrie() {
        root = null; //empty trie
    }


    public void insert(String word) {
        if (word == null)
        	return; //null
        if (word.length() == 0)
        	return; //empty 
        root = insert(root, word, 0); //recursive insert
    }

    public boolean search(String word) {
        if (word == null)
        	return false; //null is not found
        if (word.length() == 0)
        	return false; //empty is not stored

        Node x = get(root, word, 0); //follow links
        return x != null && x.isWord; //must be a word
    }

    private Node get(Node x, String word, int d) {
        if (x == null)
        	return null; //miss
        if (d == word.length())
        	return x; //reached node

        int c = word.charAt(d); //current char
        if (c < 0 || c >= R)
        	return null; //if out of alphabet
        return get(x.next[c], word, d + 1); //follow child
    }

    private Node insert(Node x, String word, int d) {
        if (x == null)
        	x = new Node(); //create path

        if (d == word.length()) {
            x.isWord = true; //mark final
            return x; //stop recursion
        }

        int c = word.charAt(d); //current char
        if (c < 0 || c >= R)
        	return x; //ignore redundant chars
        x.next[c] = insert(x.next[c], word, d + 1); //descend (and/or create)

        return x; //return subtree root
    }
}
