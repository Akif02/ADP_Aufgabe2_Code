package ad_2_2;

import java.util.Arrays;

import static ad_2.SortClassCommons.*;

/**
 * Aufgabe 2.B1 - Top-Down 3-Wege-Merge-Sort (Divide &amp; Conquer).
 * Teilt a[lo..hi] in [lo..m1], [m1+1..m2] und [m2+1..hi] und verwendet genau ein
 * einmalig angelegtes Hilfsarray aux[] der Groesse N.
 */
public class Merge3 {

    public static <T extends Comparable<? super T>> void sort(T[] a) {
        if (a.length <= 1) return;
        T[] aux = a.clone();
        sort(a, aux, 0, a.length - 1);
        assert isSorted(a);
    }

    private static <T extends Comparable<? super T>> void sort(T[] a, T[] aux, int lo, int hi) {
        if (lo >= hi) return;
        int m1 = lo + (hi - lo) / 3;
        int m2 = m1 + 1 + (hi - m1 - 1) / 2;

        sort(a, aux, lo, m1);
        sort(a, aux, m1 + 1, m2);
        sort(a, aux, m2 + 1, hi);
        merge(a, aux, lo, m1, m2, hi);
    }

    private static <T extends Comparable<? super T>> void merge(T[] a, T[] aux, int lo, int m1, int m2, int hi) {
        for (int k = lo; k <= hi; k++) {
            aux[k] = a[k];
        }

        int i = lo;
        int j = m1 + 1;
        int l = m2 + 1;
        int k = lo;

        // Phase 1: alle drei Teilbereiche enthalten noch Elemente (2 Vergleiche pro Element)
        while (i <= m1 && j <= m2 && l <= hi) {
            if (less(aux[j], aux[i])) {
                if (less(aux[l], aux[j])) {
                    a[k++] = aux[l++];
                } else {
                    a[k++] = aux[j++];
                }
            } else {
                if (less(aux[l], aux[i])) {
                    a[k++] = aux[l++];
                } else {
                    a[k++] = aux[i++];
                }
            }
        }

        // Phase 2 & 3: ein Teilbereich ist erschoepft -> 2-Wege-Merge der beiden uebrigen + Rest
        if (i > m1) {
            merge2(a, aux, k, j, m2, l, hi);
        } else if (j > m2) {
            merge2(a, aux, k, i, m1, l, hi);
        } else {
            merge2(a, aux, k, i, m1, j, m2);
        }
    }

    private static <T extends Comparable<? super T>> void merge2(T[] a, T[] aux, int k,
                                                                 int p, int pEnd, int q, int qEnd) {
        while (p <= pEnd && q <= qEnd) {
            if (less(aux[q], aux[p])) {
                a[k++] = aux[q++];
            } else {
                a[k++] = aux[p++];
            }
        }
        while (p <= pEnd) {
            a[k++] = aux[p++];
        }
        while (q <= qEnd) {
            a[k++] = aux[q++];
        }
    }

    public static void main(String[] _args) {
        String[] a = "A U F B R U C H S T I M M U N G".split(" ");
        System.out.println(Arrays.toString(a));
        sort(a);
        assert isSorted(a);
        show(a);
    }
}
