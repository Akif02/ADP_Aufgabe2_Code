package ad_2_3;

import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.StdRandom;

import static ad_2.SortClassCommons.*;
import static ad_2_3.Quick.partition;

/**
 * Aufgabe 2.C1 - Quick-Sort mit Median-von-3 Pivotwahl und Insertion-Sort-Cutoff (<= 10).
 */
public class QuickMedian3 extends QuickMedian {

    public static <T extends Comparable<? super T>> void sort(T[] a) {
        if (a.length <= 1) return;
        StdRandom.shuffle(a);
        sort(a, 0, a.length - 1);
        assert isSorted(a);
    }

    private static <T extends Comparable<? super T>> void sort(T[] a, int lo, int hi) {
        if (hi - lo + 1 <= CUTOFF) {
            insertionSort(a, lo, hi);
            return;
        }
        int mid = lo + (hi - lo) / 2;
        int medianIndex = median3(a, lo, mid, hi);
        exch(a, lo, medianIndex); // Median-Pivot an a[lo] platzieren
        int pivot = partition(a, lo, hi);
        sort(a, lo, pivot - 1);
        sort(a, pivot + 1, hi);
    }

    /** Liefert den Index des Medians aus a[i], a[j], a[k] (ohne unnoetige Vertauschungen). */
    private static <T extends Comparable<? super T>> int median3(T[] a, int i, int j, int k) {
        return less(a[i], a[j])
                ? (less(a[j], a[k]) ? j : less(a[i], a[k]) ? k : i)
                : (less(a[k], a[j]) ? j : less(a[k], a[i]) ? k : i);
    }

    public static void main(String[] args) {
        String[] a = (args.length > 0) ? new In(args[0]).readAllStrings() : "Q U I C K S O R T E X A M P L E".split(" ");
        sort(a);
        assert isSorted(a);
        show(a);
    }
}
