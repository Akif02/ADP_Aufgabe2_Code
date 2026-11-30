package ad_2_3;

import edu.princeton.cs.algs4.In;

import static ad_2.SortClassCommons.isSorted;
import static ad_2.SortClassCommons.show;

/**
 * Aufgabe 2.C1 - Quick-Sort mit Median-von-11 Pivotwahl und Insertion-Sort-Cutoff (<= 10).
 */
public class QuickMedian11 extends QuickMedian {

    public static <T extends Comparable<? super T>> void sort(T[] a) {
        QuickMedian.sort(a, 11);
    }

    public static void main(String[] args) {
        String[] a = (args.length > 0) ? new In(args[0]).readAllStrings() : "Q U I C K S O R T E X A M P L E".split(" ");
        sort(a);
        assert isSorted(a);
        show(a);
    }
}
