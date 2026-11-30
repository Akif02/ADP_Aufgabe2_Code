package ad_2_2;

import java.util.Arrays;

import static ad_2.SortClassCommons.*;

/**
 * Aufgabe 2.B2 - Optimierter 3-Wege-Merge-Sort mit den 3 Vorlesungs-Optimierungen:
 * 1. Cutoff zu Insertion-Sort fuer kleine Teilarrays (Groesse <= 7).
 * 2. Ueberspringen von merge(), wenn die 3 sortierten Teilbereiche bereits geordnet aneinanderpassen.
 * 3. Rollenwechsel zwischen src und dst in jedem Rekursionsschritt (kein Umkopieren in merge).
 */
public class Merge3Opt {

    private static final int CUTOFF = 7;

    public static <T extends Comparable<? super T>> void sort(T[] a) {
        if (a.length <= 1) return;
        T[] aux = a.clone();
        sort(aux, a, 0, a.length - 1);
        assert isSorted(a);
    }

    /** Sortiert src[lo..hi] in das Zielarray dst[lo..hi]. */
    private static <T extends Comparable<? super T>> void sort(T[] src, T[] dst, int lo, int hi) {
        // Optimierung 1: Cutoff zu Insertion-Sort fuer Teilarrays der Groesse <= 7
        if (hi - lo + 1 <= CUTOFF) {
            insertionSort(dst, lo, hi);
            return;
        }

        int m1 = lo + (hi - lo) / 3;
        int m2 = m1 + 1 + (hi - m1 - 1) / 2;

        // Optimierung 3: Rollenwechsel src <-> dst, Ergebnisse liegen danach sortiert in src
        sort(dst, src, lo, m1);
        sort(dst, src, m1 + 1, m2);
        sort(dst, src, m2 + 1, hi);

        // Optimierung 2: Bereits sortiert -> merge() ueberspringen, direkt nach dst kopieren
        if (!less(src[m1 + 1], src[m1]) && !less(src[m2 + 1], src[m2])) {
            System.arraycopy(src, lo, dst, lo, hi - lo + 1);
            return;
        }

        merge(src, dst, lo, m1, m2, hi);
    }

    private static <T extends Comparable<? super T>> void insertionSort(T[] a, int lo, int hi) {
        for (int i = lo + 1; i <= hi; i++) {
            for (int j = i; j > lo && less(a[j], a[j - 1]); j--) {
                exch(a, j, j - 1);
            }
        }
    }

    /** 3-Wege-Merge direkt von src nach dst ohne vorheriges Umkopieren. */
    private static <T extends Comparable<? super T>> void merge(T[] src, T[] dst,
                                                                int lo, int m1, int m2, int hi) {
        int i = lo;
        int j = m1 + 1;
        int l = m2 + 1;
        int k = lo;

        while (i <= m1 && j <= m2 && l <= hi) {
            if (less(src[j], src[i])) {
                if (less(src[l], src[j])) {
                    dst[k++] = src[l++];
                } else {
                    dst[k++] = src[j++];
                }
            } else {
                if (less(src[l], src[i])) {
                    dst[k++] = src[l++];
                } else {
                    dst[k++] = src[i++];
                }
            }
        }

        if (i > m1) {
            merge2(src, dst, k, j, m2, l, hi);
        } else if (j > m2) {
            merge2(src, dst, k, i, m1, l, hi);
        } else {
            merge2(src, dst, k, i, m1, j, m2);
        }
    }

    private static <T extends Comparable<? super T>> void merge2(T[] src, T[] dst, int k,
                                                                 int p, int pEnd, int q, int qEnd) {
        while (p <= pEnd && q <= qEnd) {
            if (less(src[q], src[p])) {
                dst[k++] = src[q++];
            } else {
                dst[k++] = src[p++];
            }
        }
        while (p <= pEnd) {
            dst[k++] = src[p++];
        }
        while (q <= qEnd) {
            dst[k++] = src[q++];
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
