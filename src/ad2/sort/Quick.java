package ad2.sort;

import java.util.Arrays;
import java.util.Collections;

import static ad2.sort.SortUtil.exch;
import static ad2.sort.SortUtil.less;

/** Klassisches Quick-Sort mit zufaelligem Mischen (shuffle) und 2-Wege-Partitionierung. */
public class Quick {

    public static <T extends Comparable<? super T>> void sort(T[] a) {
        shuffle(a);
        sort(a, 0, a.length - 1);
        assert SortUtil.isSorted(a);
    }

    private static <T extends Comparable<? super T>> void sort(T[] a, int lo, int hi) {
        if (hi <= lo) {
            return;
        }
        int j = partition(a, lo, hi);
        sort(a, lo, j - 1);
        sort(a, j + 1, hi);
    }

    /** 2-Wege-Partitionierung mit Pivot = a[lo]. */
    static <T extends Comparable<? super T>> int partition(T[] a, int lo, int hi) {
        int i = lo;
        int j = hi + 1;
        T pivot = a[lo];

        while (true) {
            while (less(a[++i], pivot)) {
                if (i == hi) {
                    break;
                }
            }
            while (less(pivot, a[--j])) {
                if (j == lo) {
                    break;
                }
            }
            if (i >= j) {
                break;
            }
            exch(a, i, j);
        }
        exch(a, lo, j);
        return j;
    }

    static void shuffle(Object[] a) {
        Collections.shuffle(Arrays.asList(a));
    }
}
