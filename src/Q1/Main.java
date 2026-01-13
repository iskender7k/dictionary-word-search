package Q1;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
//-----------------------------------------------------
//Title: main class
//Description: reads input from teh dictionary, applies the search with all 5 algorithms, measures time
//-----------------------------------------------------
public class Main {

    public static void main(String[] args) {

        RedBlackTree rbt =new RedBlackTree(); //create structures
        HashTable ht =new HashTable();
        RWayTrie rway =new RWayTrie();
        TernarySearchTrie tst =new TernarySearchTrie();
        ProposedMethod pm =new ProposedMethod();

        loadDictionary("words.txt", rbt, ht, rway, tst, pm); //read dictionary

        runSearches("searchlist.txt", rbt, ht, rway, tst, pm); //run searches and measure their time
    }

    private static void loadDictionary(String filename, RedBlackTree rbt, HashTable ht, RWayTrie rway, TernarySearchTrie tst, ProposedMethod pm) {

        try {
            Scanner keyboard =new Scanner(new File(filename)); //read from file

            while (keyboard.hasNextLine()) {
                String word = keyboard.nextLine().trim(); //look at every line
                if (word.length() == 0)
                	continue;
                rbt.insert(word); //store word in each structure
                ht.insert(word);
                rway.insert(word);
                tst.insert(word);
                pm.insert(word);
            }

            keyboard.close();
        } catch (FileNotFoundException e) { //if file is not found
            System.out.println("Could not open file: " + filename);
        }
    }

    private static void runSearches(String filename, RedBlackTree rbt, HashTable ht,RWayTrie rway, TernarySearchTrie tst, ProposedMethod pm) {

        try {
            Scanner keyboard = new Scanner(new File(filename)); //read from file

            while (keyboard.hasNextLine()) {
                String target = keyboard.nextLine().trim(); //look at every line
                if (target.length() == 0)
                	continue;

                long t1 = System.nanoTime();
                boolean rbtFound = rbt.search(target); //Red-Black Tree
                long t2 = System.nanoTime();

                long t3 = System.nanoTime(); 
                boolean htFound = ht.search(target); //Hash Table
                long t4 = System.nanoTime();

                long t5 = System.nanoTime();
                boolean rwayFound = rway.search(target); //R-way Trie

                long t6 = System.nanoTime();

                long t7 = System.nanoTime();
                boolean tstFound = tst.search(target); //Ternary Search Trie
                long t8 = System.nanoTime();

                long t9 = System.nanoTime();
                boolean pmFound = pm.search(target); //Proposed Method
                long t10 = System.nanoTime();

                if (rbtFound) { //if the word exists, print times
                    System.out.println("The word " + target + " is in the dictionary");
                    System.out.println("Red-Black Tree search time: " +(t2-t1)+ " ns");
                    System.out.println("Hash Table search time: " +(t4-t3)+ " ns");
                    System.out.println("R-way Trie search time: " +(t6-t5)+ " ns");
                    System.out.println("Ternary Search Trie search time: " +(t8-t7)+ " ns");
                    System.out.println("Proposed method search time: " +(t10-t9)+ " ns");
                }
                else //if not, no time measurements
                    System.out.println("The word " +target+ " is not in the dictionary");
            }

            keyboard.close();
        } catch (FileNotFoundException e) { //if file is not found
            System.out.println("Could not open file: " + filename);
        }
    }
}


