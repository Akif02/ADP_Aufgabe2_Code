package ad_2_3;

import edu.princeton.cs.algs4.StdRandom;

import static ad_2.SortClassCommons.*;
import static ad_2_3.Quick.partition;

/**
 * Gemeinsame Hilfsklasse fuer Aufgabe 2.C1:
 * Quick-Sort mit Median-von-k Pivotwahl (k = 5, 11) sowie Insertion-Sort-Cutoff
 * fuer Teilarrays der Groesse <= 10.
 */
abstract class QuickMedian {

    static final int CUTOFF = 10;

    static <T extends Comparable<? super T>> void sort(T[] a, int k) {
        if (a.length <= 1) return;
        StdRandom.shuffle(a);
        int[] samplePos = new int[k];
        sort(a, 0, a.length - 1, k, samplePos);
        assert isSorted(a);
    }

    private static <T extends Comparable<? super T>> void sort(T[] a, int lo, int hi, int k, int[] samplePos) {
        if (hi - lo + 1 <= CUTOFF) {
            insertionSort(a, lo, hi);
            return;
        }
        int medianIndex = medianOfK(a, lo, hi, k, samplePos);
        exch(a, lo, medianIndex); // Median-Pivot an a[lo] platzieren
        int pivot = partition(a, lo, hi);
        sort(a, lo, pivot - 1, k, samplePos);
        sort(a, pivot + 1, hi, k, samplePos);
    }

    static <T extends Comparable<? super T>> void insertionSort(T[] a, int lo, int hi) {
        for (int i = lo + 1; i <= hi; i++) {
            for (int j = i; j > lo && less(a[j], a[j - 1]); j--) {
                exch(a, j, j - 1);
            }
        }
    }

    /**
     * Waehlt k gleichmaessig ueber a[lo..hi] verteilte Stichproben, sortiert diese per
     * Insertion-Sort an ihren Positionen und liefert den Median-Index zurueck.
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
