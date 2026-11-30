package ad_2;

import edu.princeton.cs.algs4.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class SortCompare {

    static double time(Sorter alg, Double[] a) throws ReflectionException {
        Double[] aToSort = a;
        // für HEAPSORT muss die Eingabe zuvor in ein um 1 vergrößertes Array umkopiert werden
        if (alg == Sorter.HEAP) {
            aToSort = prepareForHeap(a);
        }
        Stopwatch timer = new Stopwatch();
        SortClassWrapper.doSort(alg, aToSort);
        double time = timer.elapsedTime();
        // für HEAPSORT muss das Ergebnis aus der aToSort Kopie zurück übertragen werden
        if (alg == Sorter.HEAP) {
            System.arraycopy(aToSort, 1, a, 0, a.length);
        }
        return time;
    }

    private static Double[] prepareForHeap(Double[] a) {
        Double[] aPlusOne = Arrays.copyOf(a, a.length + 1);
        System.arraycopy(a, 0, aPlusOne, 1, a.length);
        return aPlusOne;
    }

    static Double[] genData(int length) {
        Set<Double> controlSet = new HashSet<>();
        Double[] a = new Double[length];
        for (int i = 0; i < length; i++) {
            double d = StdRandom.uniform();
            while (!controlSet.add(d)) {
                d = StdRandom.uniform();
            }
            a[i] = d;
        }
        return a;
    }

    public static void main(String[] args) throws ReflectionException {
        Sorter alg1 = Sorter.valueOf(args[0]);
        Sorter alg2 = Sorter.valueOf(args[1]);
        int N = Integer.parseInt(args[2]);
        int repeat = Integer.parseInt(args[3]);
        compare(alg1, alg2, N, repeat);
    }

    private static void compare(Sorter alg1, Sorter alg2, int length, int repeat) throws ReflectionException {
        for (int i = 1; i <= repeat; i++) {
            Double[] data = genData(length);
            double t1 = time(alg1, data.clone());
            double t2 = time(alg2, data.clone());
            StdOut.printf("For %d random Doubles %s is %1.4f times faster than %s\n", length, alg1, t2 / t1, alg2);
            StdOut.printf("N = %d: %s:%.5f ms %s:%.5f ms ratio t1/t2:%1.4f%n", length, alg1, t1, alg2, t2, t1 / t2);
        }
    }
}
