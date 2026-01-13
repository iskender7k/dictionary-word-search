package Q1;
//-----------------------------------------------------
//Title: proposed method class
//Description: uses 3 way string quicksort, then uses binary search on the sorted array.
//-----------------------------------------------------
public class ProposedMethod {

    private static final int CUTOFF = 15; //insertion sort threshold

    private String[] a; //dynamic array
    private int n; //sorted count
    private boolean sorted; //sort state

    public ProposedMethod() {
        a = new String[1024]; //capacity at first
        n = 0; //empty
        sorted = false; //not sorted yet
    }

    public void insert(String word) {
        if (word == null) //null
        	return;
        if (word.length() == 0) //empty
        	return;
        if (n == a.length) //expand array
        	grow();
        a[n++] = word; //append
        sorted = false; //invalidate order
    }

    public boolean search(String word) {
        if (word == null) //null is not found
        	return false;
        if (word.length() == 0) //empty is not stored
        	return false;

        if (!sorted) {
            sort();
            sorted = true; //mark sorted
        }

        return binarySearch(word);
    }

    private void grow() {
        String[] b = new String[a.length * 2]; //double the size
        for (int i = 0; i < a.length; i++)
        	b[i] = a[i]; //copy elements
        a = b; //replace array
    }

    private void sort() {
        if (n <= 1) //nothing to sort
        	return;
        sort(a, 0, n - 1, 0); //sort used range
    }

    private static void sort(String[] arr, int lo, int hi, int d) {

        if (hi <= lo + CUTOFF) {
            insertion(arr, lo, hi, d); //small subarray
            return;
        }

        int lt = lo, gt = hi; //partition bounds
        int v = charAt(arr[lo], d); //pivot
        int i = lo + 1; //index

        while (i <= gt) {
            int t = charAt(arr[i], d); //current char
            if (t < v)
            	exch(arr, lt++, i++); //move left
            else if (t > v)
            	exch(arr, i, gt--); //move right
            else
            	i++; //equal
        }

        sort(arr, lo, lt - 1, d); //less than part
        if (v >= 0)
        	sort(arr, lt, gt, d + 1); //equal part, next char
        sort(arr, gt + 1, hi, d); //greater than part
    }

    private static int charAt(String s, int d) {
        if (d == s.length()) //end of string
        	return -1;
        return s.charAt(d); //character code
    }

    private static void insertion(String[] arr, int lo, int hi, int d) {
        for (int i = lo; i <= hi; i++) {
            for (int j = i; j > lo && less(arr[j], arr[j - 1], d); j--) 
                exch(arr, j, j - 1); //swap
        }
    }

    private static boolean less(String v, String w, int d) {
        // Compare v and w starting at index d
        int minLen = (v.length() < w.length()) ? v.length() : w.length();
        for (int i = d; i < minLen; i++) {
            char cv = v.charAt(i);
            char cw = w.charAt(i);
            if (cv < cw) //smaller char
            	return true;
            if (cv > cw) //bigger char
            	return false;
        }
        return v.length() < w.length(); //select shorter one
    }

    private static void exch(String[] arr, int i, int j) {
        String tmp = arr[i]; //temp
        arr[i] = arr[j]; //swap
        arr[j] = tmp;
    }

    private boolean binarySearch(String key) {
        int lo = 0; //lower bound
        int hi = n - 1; //upper bound

        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2; //midpoint
            int cmp = key.compareTo(a[mid]);

            if (cmp < 0)
            	hi = mid - 1; //search left
            else if (cmp > 0)
            	lo = mid + 1; //search right
            else
            	return true; //match found
        }
        return false; //not found
    }
}
