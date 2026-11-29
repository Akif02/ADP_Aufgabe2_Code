package ad2.sort;

import static ad2.sort.SortUtil.exch;
import static ad2.sort.SortUtil.less;

/**
 * Aufgabe 2.C1 – Optimiertes Quick-Sort mit Median-von-3, Median-von-5 und Median-von-11
 * Pivotwahl sowie Wechsel zu Insertion-Sort fuer Teilarrays der Groesse <= 10.
 */
public class QuickMedian {

    private static final int CUTOFF = 10;

    public static <T extends Comparable<? super T>> void sort3(T[] a) {
        sort(a, 3);
    }

    public static <T extends Comparable<? super T>> void sort5(T[] a) {
        sort(a, 5);
    }

    public static <T extends Comparable<? super T>> void sort11(T[] a) {
        sort(a, 11);
    }

    public static <T extends Comparable<? super T>> void sort(T[] a, int k) {
        Quick.shuffle(a);
        int[] samplePos = (k == 3) ? null : new int[k];
        sort(a, 0, a.length - 1, k, samplePos);
        assert SortUtil.isSorted(a);
    }

    private static <T extends Comparable<? super T>> void sort(T[] a, int lo, int hi, int k, int[] samplePos) {
        if (hi - lo + 1 <= CUTOFF) {
            SortUtil.insertionSort(a, lo, hi);
            return;
        }
        int medianIndex = (k == 3) ? medianOf3(a, lo, hi) : medianOfK(a, lo, hi, k, samplePos);
        exch(a, lo, medianIndex); // Pivot an a[lo] platzieren
        int j = Quick.partition(a, lo, hi);
        sort(a, lo, j - 1, k, samplePos);
        sort(a, j + 1, hi, k, samplePos);
    }

    /** Direkter Median-von-3 fuer a[lo], a[mid], a[hi]. */
    private static <T extends Comparable<? super T>> int medianOf3(T[] a, int lo, int hi) {
        int mid = lo + (hi - lo) / 2;
        if (less(a[mid], a[lo])) exch(a, lo, mid);
        if (less(a[hi], a[lo]))  exch(a, lo, hi);
        if (less(a[hi], a[mid])) exch(a, mid, hi);
        return mid;
    }

    /**
     * Waehlt k gleichmaessig ueber a[lo..hi] verteilte Stichproben, sortiert diese per
     * Insertion-Sort an ihren Positionen (laut Aufgabe erlaubt) und gibt den Median-Index zurueck.
     */
    private static <T extends Comparable<? super T>> int medianOfK(T[] a, int lo, int hi, int k, int[] pos) {
        int n = hi - lo + 1;
        for (int s = 0; s < k; s++) {
            pos[s] = lo + (int) ((long) s * (n - 1) / (k - 1));
        }
        for (int s = 1; s < k; s++) {
            for (int t = s; t > 0 && less(a[pos[t]], a[pos[t - 1]]); t--) {
                exch(a, pos[t], pos[t - 1]);
            }
        }
        return pos[k / 2];
    }
}
