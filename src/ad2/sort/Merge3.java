package ad2.sort;

import static ad2.sort.SortUtil.less;

/**
 * Aufgabe 2.B1 – Top-Down 3-Wege-Merge-Sort (Divide & Conquer).
 *
 * Teilt a[lo..hi] in die drei Teilbereiche [lo..m1], [m1+1..m2] und [m2+1..hi].
 * Minimaler Zusatzspeicher: genau ein Hilfsarray aux[] der Groesse N, das einmalig
 * vor der Rekursion angelegt wird.
 */
public class Merge3 {

    public static <T extends Comparable<? super T>> void sort(T[] a) {
        if (a.length <= 1) {
            return;
        }
        @SuppressWarnings("unchecked")
        T[] aux = (T[]) new Comparable<?>[a.length];
        sort(a, aux, 0, a.length - 1);
        assert SortUtil.isSorted(a);
    }

    private static <T extends Comparable<? super T>> void sort(T[] a, T[] aux, int lo, int hi) {
        if (hi <= lo) {
            return;
        }
        int m1 = lo + (hi - lo) / 3;
        int m2 = m1 + 1 + (hi - m1 - 1) / 2;

        sort(a, aux, lo, m1);
        sort(a, aux, m1 + 1, m2);
        sort(a, aux, m2 + 1, hi);
        merge(a, aux, lo, m1, m2, hi);
    }

    /** 3-Wege-Merge der sortierten Teilbereiche a[lo..m1], a[m1+1..m2] und a[m2+1..hi]. */
    static <T extends Comparable<? super T>> void merge(T[] a, T[] aux, int lo, int m1, int m2, int hi) {
        for (int k = lo; k <= hi; k++) {
            aux[k] = a[k];
        }

        int i = lo;
        int j = m1 + 1;
        int l = m2 + 1;
        int k = lo;

        // Phase 1: alle drei Teile enthalten noch Elemente (2 Vergleiche pro Element)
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

        // Phase 2 & 3: ein Teil ist leer -> 2-Wege-Merge der beiden uebrigen Teile + Rest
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
}
