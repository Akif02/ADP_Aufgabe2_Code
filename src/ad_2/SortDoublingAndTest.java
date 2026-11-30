package ad_2;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Korrektheitstests und Verdoppelungstest fuer die Aufgaben 2.B und 2.C1
 * ueber das offizielle Uni-Framework (Sorter, SortClassWrapper, SortCompare, Stopwatch).
 *
 * Aufrufe:
 *   java -ea ad_2.SortDoublingAndTest                     -> Tests + Verdoppelungstest
 *   java -ea ad_2.SortDoublingAndTest test                -> nur Korrektheitstests
 *   java ad_2.SortDoublingAndTest doubling 16000 512000 5 -> Verdoppelungstest
 */
public class SortDoublingAndTest {

    private static final Sorter[] TASK_SORTERS = {
            Sorter.MERGE3,
            Sorter.MERGE3OPT,
            Sorter.QUICKMEDIAN3,
            Sorter.QUICKMEDIAN5,
            Sorter.QUICKMEDIAN11
    };

    private static final Sorter[] DOUBLING_SORTERS = {
            Sorter.QUICK,
            Sorter.QUICKMEDIAN3,
            Sorter.QUICKMEDIAN5,
            Sorter.QUICKMEDIAN11,
            Sorter.MERGE3,
            Sorter.MERGE3OPT
    };

    public static void main(String[] args) throws ReflectionException {
        if (args.length == 0) {
            runTests();
            System.out.println();
            runDoubling(16_000, 512_000, 5);
            return;
        }
        switch (args[0]) {
            case "test" -> runTests();
            case "doubling" -> runDoubling(
                    Integer.parseInt(args[1]),
                    Integer.parseInt(args[2]),
                    Integer.parseInt(args[3])
            );
            default -> System.out.println("Verwendung: test | doubling <startN> <maxN> <repeat>");
        }
    }

    /** Korrektheitstests: leer, 1 Element, kleine Groessen, zufaellig, sortiert, umgekehrt, Duplikate + Stabilitaet. */
    public static void runTests() throws ReflectionException {
        System.out.println("=== Korrektheitstests ueber ad_2.SortClassWrapper ===");
        Random rnd = new Random(4711);
        int[] sizes = {0, 1, 2, 3, 4, 5, 7, 8, 10, 11, 12, 27, 100, 1_000, 10_000};
        String[] kindNames = {"zufaellig", "sortiert", "umgekehrt", "Duplikate"};

        for (Sorter alg : TASK_SORTERS) {
            for (int n : sizes) {
                for (int kind = 0; kind < 4; kind++) {
                    Double[] a = new Double[n];
                    for (int i = 0; i < n; i++) {
                        a[i] = switch (kind) {
                            case 0 -> rnd.nextDouble();
                            case 1 -> (double) i;
                            case 2 -> (double) (n - i);
                            default -> (double) rnd.nextInt(5);
                        };
                    }
                    Double[] expected = a.clone();
                    Arrays.sort(expected);
                    SortClassWrapper.doSort(alg, a);
                    if (!Arrays.equals(a, expected)) {
                        throw new AssertionError(alg + " fehlgeschlagen bei n=" + n + " (" + kindNames[kind] + ")");
                    }
                }
            }
            System.out.println("  " + alg + " (" + alg.getSorterClass().getName() + "): OK");
        }

        // Stabilitaetstest fuer Merge3 und Merge3Opt
        for (Sorter alg : new Sorter[]{Sorter.MERGE3, Sorter.MERGE3OPT}) {
            Pair[] pairs = new Pair[5_000];
            for (int i = 0; i < pairs.length; i++) {
                pairs[i] = new Pair(rnd.nextInt(50), i);
            }
            SortClassWrapper.doSort(alg, pairs);
            for (int i = 1; i < pairs.length; i++) {
                if (pairs[i - 1].key > pairs[i].key
                        || (pairs[i - 1].key == pairs[i].key && pairs[i - 1].originalIndex > pairs[i].originalIndex)) {
                    throw new AssertionError(alg + " ist nicht stabil!");
                }
            }
            System.out.println("  " + alg + ": stabil");
        }
    }

    /** Verdoppelungstest fuer alle 6 Sortierverfahren ueber ad_2.SortCompare.time / genData. */
    public static void runDoubling(int startN, int maxN, int repeat) throws ReflectionException {
        System.out.println("=== Verdoppelungstest ueber ad_2.SortCompare (ms pro Lauf / Ratio, Mittel ueber " + repeat + " Laeufe) ===");

        // JIT-Warmup (damit C2-Kompilierung fuer alle Verfahren abgeschlossen ist)
        for (int w = 0; w < 15; w++) {
            Double[] warmup = SortCompare.genData(Math.max(startN, 32_000));
            for (Sorter alg : DOUBLING_SORTERS) {
                SortCompare.time(alg, warmup.clone());
            }
        }

        double[] prev = new double[DOUBLING_SORTERS.length];
        System.out.printf(Locale.US, "%9s", "N");
        for (Sorter alg : DOUBLING_SORTERS) {
            System.out.printf(Locale.US, " %18s", alg.name());
        }
        System.out.println();

        for (int n = startN; n <= maxN; n *= 2) {
            double[] totals = new double[DOUBLING_SORTERS.length];
            for (int r = 0; r < repeat; r++) {
                Double[] data = SortCompare.genData(n);
                for (int i = 0; i < DOUBLING_SORTERS.length; i++) {
                    totals[i] += SortCompare.time(DOUBLING_SORTERS[i], data.clone());
                }
            }
            System.out.printf(Locale.US, "%9d", n);
            for (int i = 0; i < DOUBLING_SORTERS.length; i++) {
                double avg = totals[i] / repeat;
                if (prev[i] == 0.0) {
                    System.out.printf(Locale.US, " %11.2f %6s", avg, "-");
                } else {
                    System.out.printf(Locale.US, " %11.2f %6.2f", avg, avg / prev[i]);
                }
                prev[i] = avg;
            }
            System.out.println();
        }
    }

    private record Pair(int key, int originalIndex) implements Comparable<Pair> {
        @Override
        public int compareTo(Pair other) {
            return Integer.compare(this.key, other.key);
        }
    }
}
