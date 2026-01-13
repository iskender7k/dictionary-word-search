package Q1;
//-----------------------------------------------------
//Title: hash table class
//Description: applies the hash table algorithm to a list of strings
//-----------------------------------------------------
public class HashTable {

    private static final int INIT_CAPACITY = 1024; //initial count
    private static final int MAX_CHAIN_LENGTH = 10; //resize treshold

    private int n; //number of stored words
    private int m; // number of buckets
    private Node[] table; // buckets

    private static class Node {
        String key; //stored word
        Node next; //next in chain

        Node(String key, Node next) {
            this.key = key; //key init
            this.next = next; //chain link
        }
    }

    public HashTable() { 
        this.m = INIT_CAPACITY; //initial size
        this.table = new Node[m]; //bucket array
        this.n = 0; //empty table
    }


    public void insert(String word) { //add new word
        if (word == null) //null
        	return;
        if (word.length() == 0) //empty
        	return;

        if (n >= MAX_CHAIN_LENGTH * m) //chain too long
        	resize(2 * m); //make table bigger

        int i = hash(word); //bucket index

        Node x = table[i]; //scan chain
        while (x != null) {
            if (x.key.equals(word)) //duplicate
            	return;
            x = x.next;
        }

        table[i] = new Node(word, table[i]); //insert at head
        n++; //increase count
    }

    public boolean search(String word) { //returns true if word exists
        if (word == null) //null
        	return false;

        int i = hash(word); //bucket index
        Node x = table[i]; //traverse
        while (x != null) {
            if (x.key.equals(word)) //match
            	return true;
            x = x.next;
        }
        return false; //not found
    }

    private int hash(String key) {
        int h = key.hashCode(); //raw
        h = h & 0x7fffffff; //should be positive
        return h % m; //to bucket
    }

    private void resize(int newM) {
        Node[] oldTable = table; //old buckets
        int oldM = m; //old size

        m = newM; //new size
        table = new Node[m]; //new table
        n = 0; //reset count

        for (int i = 0; i < oldM; i++) { //rehash all
            Node x = oldTable[i];
            while (x != null) {
                insert(x.key); //reinsert key
                x = x.next;
            }
        }
    }
}
