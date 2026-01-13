package Q1;

import java.io.*;
import java.util.*;

/**
 * -----------------------------------------------------
 * Title: Tester class
 * Description:
 * Generates additional test data (dictionary + search lists) to highlight key test points:
 * 1) Found-only baseline
 * 2) First-hit cost (isolates ProposedMethod lazy sort)
 * 3) Warmed-up repeated hits (after ProposedMethod is sorted)
 * 4) Prefix-heavy hits (trie path reuse)
 * 5) Length extremes (very short vs very long words)
 * 6) Special characters/hyphens (robustness, trie R=256 behavior)
 * 7) Duplicate query pressure (cache-like repeated searches)
 *
 * Then runs searches with the same timing style as your Main, but:
 * - It prints timings for each set
 * - It can optionally print miss counts too
 * -----------------------------------------------------
 */
public class Tester {

    // Change these if you want
    private static final String EXISTING_DICT_FILE = "words.txt";  // your original dictionary file
    private static final String OUT_DIR = ".";                     // current directory

    private static final int BASE_QUERY_COUNT = 2000;              // per test set (adjust)
    private static final long RANDOM_SEED = 1234567L;

    public static void main(String[] args) {

        List<String> dictionary = loadIfExists(EXISTING_DICT_FILE);

        // If words.txt not found, generate a synthetic dictionary so tester still works
        if (dictionary.isEmpty()) {
            dictionary = generateSyntheticDictionary(50_000, 3, 14, "abcdefghijklmnopqrstuvwxyz", RANDOM_SEED);
            writeLines(path("words_generated.txt"), dictionary);
            System.out.println("words.txt not found. Generated dictionary: words_generated.txt");
        } else {
            System.out.println("Loaded dictionary from: " + EXISTING_DICT_FILE);
        }

        dictionary = normalizeUnique(dictionary);

        // Build test sets (each produces a searchlist file)
        List<TestSet> sets = new ArrayList<>();

        sets.add(buildFoundBaseline(dictionary));
        sets.add(buildFirstHitSortCost(dictionary));
        sets.add(buildWarmHitsAfterSort(dictionary));
        sets.add(buildPrefixHeavyHits(dictionary));
        sets.add(buildLengthExtremes(dictionary));
        sets.add(buildSpecialChars(dictionary));
        sets.add(buildDuplicatePressure(dictionary));

        // Write search lists to files
        for (TestSet ts : sets) {
            writeLines(path(ts.fileName), ts.queries);
        }

        // Run each set through your algorithms and print timings
        for (TestSet ts : sets) {
            System.out.println();
            System.out.println("========================================");
            System.out.println("TEST SET: " + ts.name);
            System.out.println("What it tests: " + ts.purpose);
            System.out.println("Search file: " + ts.fileName);
            System.out.println("Queries: " + ts.queries.size());
            System.out.println("========================================");

            runSet(ts, dictionary);
        }

        System.out.println();
        System.out.println("All test files generated in: " + OUT_DIR);
    }

    // -------------------------------------------------
    // Running a test set using YOUR exact structures
    // -------------------------------------------------

    private static void runSet(TestSet ts, List<String> dictionary) {

        // Build fresh structures for each set so ProposedMethod sorting behavior can be isolated per set
        RedBlackTree rbt = new RedBlackTree();
        HashTable ht = new HashTable();
        RWayTrie rway = new RWayTrie();
        TernarySearchTrie tst = new TernarySearchTrie();
        ProposedMethod pm = new ProposedMethod();

        for (String w : dictionary) {
            rbt.insert(w);
            ht.insert(w);
            rway.insert(w);
            tst.insert(w);
            pm.insert(w);
        }

        long totalRbt = 0;
        long totalHt = 0;
        long totalRway = 0;
        long totalTst = 0;
        long totalPm = 0;

        int foundCount = 0;
        int missCount = 0;

        // We measure only for words found, matching your Main's idea
        // But we still track misses as a test point
        for (String target : ts.queries) {
            boolean isFound = rbt.search(target); // ground truth based on rbt
            if (!isFound) {
                missCount++;
                continue;
            }

            foundCount++;

            long t1 = System.nanoTime();
            rbt.search(target);
            long t2 = System.nanoTime();
            totalRbt += (t2 - t1);

            long t3 = System.nanoTime();
            ht.search(target);
            long t4 = System.nanoTime();
            totalHt += (t4 - t3);

            long t5 = System.nanoTime();
            rway.search(target);
            long t6 = System.nanoTime();
            totalRway += (t6 - t5);

            long t7 = System.nanoTime();
            tst.search(target);
            long t8 = System.nanoTime();
            totalTst += (t8 - t7);

            long t9 = System.nanoTime();
            pm.search(target);
            long t10 = System.nanoTime();
            totalPm += (t10 - t9);
        }

        // Output: totals and ns/query
        System.out.println("Found queries measured: " + foundCount);
        System.out.println("Missed queries skipped: " + missCount);

        if (foundCount == 0) {
            System.out.println("No found queries in this set, so timing output is empty (same behavior as Main).");
            return;
        }

        System.out.println("Red-Black Tree total time: " + totalRbt + " ns | avg: " + (totalRbt / foundCount) + " ns");
        System.out.println("Hash Table total time: " + totalHt + " ns | avg: " + (totalHt / foundCount) + " ns");
        System.out.println("R-way Trie total time: " + totalRway + " ns | avg: " + (totalRway / foundCount) + " ns");
        System.out.println("Ternary Search Trie total time: " + totalTst + " ns | avg: " + (totalTst / foundCount) + " ns");
        System.out.println("Proposed method total time: " + totalPm + " ns | avg: " + (totalPm / foundCount) + " ns");
    }

    // -------------------------------------------------
    // Test set generators (key test points)
    // -------------------------------------------------

    private static TestSet buildFoundBaseline(List<String> dict) {
        List<String> queries = sampleHits(dict, BASE_QUERY_COUNT, RANDOM_SEED);
        return new TestSet(
                "Found-only baseline",
                "Pure successful-search baseline. Produces timings for all algorithms with no miss noise.",
                "search_found_baseline.txt",
                queries
        );
    }

    private static TestSet buildFirstHitSortCost(List<String> dict) {
        // First query is guaranteed to be found. Then a few more found queries.
        // This isolates the first-call sorting cost in ProposedMethod.
        List<String> queries = new ArrayList<>();
        queries.add(dict.get(0)); // guaranteed hit
        queries.addAll(sampleHits(dict, 200, RANDOM_SEED + 1));
        return new TestSet(
                "First-hit sort cost",
                "Isolates ProposedMethod lazy sort cost. The first successful search triggers sorting.",
                "search_first_hit_sort_cost.txt",
                queries
        );
    }

    private static TestSet buildWarmHitsAfterSort(List<String> dict) {
        // Warmup: one hit first, then many hits to measure after sorting is done.
        List<String> queries = new ArrayList<>();
        queries.add(dict.get(0)); // triggers sorting in pm on first hit
        queries.addAll(sampleHits(dict, BASE_QUERY_COUNT, RANDOM_SEED + 2));
        return new TestSet(
                "Warm hits after sort",
                "Measures ProposedMethod after it has already sorted once (more fair for steady-state).",
                "search_warm_hits_after_sort.txt",
                queries
        );
    }

    private static TestSet buildPrefixHeavyHits(List<String> dict) {
        // Find a common prefix by selecting a word and using its first 3 letters
        Random rnd = new Random(RANDOM_SEED + 3);
        String base = dict.get(rnd.nextInt(dict.size()));
        int prefLen = Math.min(3, base.length());
        String prefix = base.substring(0, prefLen);

        ArrayList<String> prefWords = new ArrayList<>();
        for (String w : dict) {
            if (w.length() >= prefLen && w.startsWith(prefix)) {
                prefWords.add(w);
            }
            if (prefWords.size() >= BASE_QUERY_COUNT) break;
        }

        // If not enough prefix words exist, just fall back to hits
        List<String> queries;
        if (prefWords.size() < 200) {
            queries = sampleHits(dict, BASE_QUERY_COUNT, RANDOM_SEED + 33);
        } else {
            queries = sampleHits(prefWords, BASE_QUERY_COUNT, RANDOM_SEED + 4);
        }

        return new TestSet(
                "Prefix-heavy hits",
                "Stresses trie structures with shared prefix paths (many queries traverse similar initial nodes).",
                "search_prefix_heavy_hits.txt",
                queries
        );
    }

    private static TestSet buildLengthExtremes(List<String> dict) {
        // collect very short and very long words from dictionary
        List<String> shortWords = new ArrayList<>();
        List<String> longWords = new ArrayList<>();

        for (String w : dict) {
            if (w.length() <= 4) shortWords.add(w);
            if (w.length() >= 15) longWords.add(w);
        }

        List<String> queries = new ArrayList<>();
        queries.addAll(sampleHits(shortWords.isEmpty() ? dict : shortWords, BASE_QUERY_COUNT / 2, RANDOM_SEED + 5));
        queries.addAll(sampleHits(longWords.isEmpty() ? dict : longWords, BASE_QUERY_COUNT / 2, RANDOM_SEED + 6));

        return new TestSet(
                "Length extremes",
                "Compares short vs long keys. Tries often scale with length, trees depend on comparisons, hash depends on hashing cost.",
                "search_length_extremes.txt",
                queries
        );
    }

    private static TestSet buildSpecialChars(List<String> dict) {
        // This set is mainly a robustness test.
        // Your dictionary likely has only letters, so most will be misses.
        // But we still include some hits to keep timing printed.
        List<String> queries = new ArrayList<>();
        queries.addAll(sampleHits(dict, 500, RANDOM_SEED + 7)); // ensure timing exists

        // generate additional strings with hyphens/apostrophes and weird chars
        Random rnd = new Random(RANDOM_SEED + 8);
        String extras = "-'";

        for (int i = 0; i < BASE_QUERY_COUNT - 500; i++) {
            String w = dict.get(rnd.nextInt(dict.size()));
            String mutated = injectChar(w, extras.charAt(rnd.nextInt(extras.length())), rnd);
            queries.add(mutated);
        }

        return new TestSet(
                "Special characters",
                "Robustness: tests behavior with hyphen/apostrophe. RWayTrie supports ASCII (R=256), others compare full strings.",
                "search_special_chars.txt",
                queries
        );
    }

    private static TestSet buildDuplicatePressure(List<String> dict) {
        // Repeatedly search a small hot set
        List<String> hot = sampleHits(dict, 50, RANDOM_SEED + 9);
        Random rnd = new Random(RANDOM_SEED + 10);

        List<String> queries = new ArrayList<>();
        for (int i = 0; i < BASE_QUERY_COUNT; i++) {
            queries.add(hot.get(rnd.nextInt(hot.size())));
        }

        return new TestSet(
                "Duplicate pressure",
                "Cache-like workload: repeated queries. Helps observe constant factors and repeated traversal effects.",
                "search_duplicate_pressure.txt",
                queries
        );
    }

    // -------------------------------------------------
    // Helpers
    // -------------------------------------------------

    private static String injectChar(String w, char c, Random rnd) {
        if (w.length() == 0) return String.valueOf(c);
        int pos = 1 + rnd.nextInt(w.length()); // avoid always at start
        return w.substring(0, pos) + c + w.substring(pos);
    }

    private static List<String> sampleHits(List<String> source, int count, long seed) {
        if (source.isEmpty()) return new ArrayList<>();
        Random rnd = new Random(seed);
        ArrayList<String> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            out.add(source.get(rnd.nextInt(source.size())));
        }
        return out;
    }

    private static List<String> loadIfExists(String fileName) {
        File f = new File(fileName);
        if (!f.exists()) return Collections.emptyList();
        ArrayList<String> lines = new ArrayList<>();
        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                lines.add(sc.nextLine());
            }
        } catch (Exception e) {
            return Collections.emptyList();
        }
        return lines;
    }

    private static List<String> normalizeUnique(List<String> words) {
        HashSet<String> seen = new HashSet<>();
        ArrayList<String> out = new ArrayList<>();
        for (String w : words) {
            if (w == null) continue;
            String x = w.trim();
            if (x.length() == 0) continue;
            if (seen.add(x)) out.add(x);
        }
        return out;
    }

    private static List<String> generateSyntheticDictionary(int n, int minLen, int maxLen, String alphabet, long seed) {
        Random rnd = new Random(seed);
        HashSet<String> seen = new HashSet<>();
        ArrayList<String> dict = new ArrayList<>(n);
        while (dict.size() < n) {
            int len = minLen + rnd.nextInt(maxLen - minLen + 1);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < len; i++) {
                sb.append(alphabet.charAt(rnd.nextInt(alphabet.length())));
            }
            String w = sb.toString();
            if (seen.add(w)) dict.add(w);
        }
        return dict;
    }

    private static void writeLines(String fileName, List<String> lines) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            for (String s : lines) pw.println(s);
        } catch (IOException e) {
            System.out.println("Could not write file: " + fileName);
        }
    }

    private static String path(String fileName) {
        if (OUT_DIR.equals(".")) return fileName;
        return OUT_DIR + File.separator + fileName;
    }

    private static class TestSet {
        String name;
        String purpose;
        String fileName;
        List<String> queries;

        TestSet(String name, String purpose, String fileName, List<String> queries) {
            this.name = name;
            this.purpose = purpose;
            this.fileName = fileName;
            this.queries = queries;
        }
    }
}
