package ad2.sort;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Vergleich der Sortierverfahren (Aufgaben 2.B und 2.C1):
 * Korrektheitstests, direkte Laufzeitvergleiche (compare) und Verdoppelungstest (doubling).
 *
 * Aufrufe:
 *   java -ea ad2.sort.SortCompare                            -> fuehrt Test, Compare und Doubling aus
 *   java -ea ad2.sort.SortCompare test                       -> nur Korrektheitstests
 *   java ad2.sort.SortCompare compare Quick3 Quick 100000 10 -> direkter Vergleich
 *   java ad2.sort.SortCompare doubling 16000 256000 5        -> Verdoppelungstest
 */
public class SortCompare {

    private static final String[] ALGS = {"Quick", "Quick3", "Quick5", "Quick11", "Merge3", "Merge3Opt"};
    private static final Random RND = new Random(4711);

    public static double time(String alg, Double[] a) {
        long start = System.nanoTime();
        switch (alg) {
            case "Quick"     -> Quick.sort(a);
            case "Quick3"    -> QuickMedian.sort3(a);
            case "Quick5"    -> QuickMedian.sort5(a);
            case "Quick11"   -> QuickMedian.sort11(a);
            case "Merge3"    -> Merge3.sort(a);
            case "Merge3Opt" -> Merge3Opt.sort(a);
            default -> throw new IllegalArgumentException("Unbekanntes Verfahren: " + alg);
        }
        return (System.nanoTime() - start) / 1e6; // ms
    }

    /** Gesamtzeit in ms fuer trials zufaellige Double-Arrays der Groesse n. */
    public static double timeRandomInput(String alg, int n, int trials) {
        double total = 0.0;
        for (int t = 0; t < trials; t++) {
            Double[] a = new Double[n];
            for (int i = 0; i < n; i++) {
                a[i] = RND.nextDouble();
            }
            total += time(alg, a);
        }
        return total;
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            test();
            System.out.println();
            compareSummary(200_000, 10);
            System.out.println();
            doubling(16_000, 512_000, 5);
            return;
        }

        switch (args[0]) {
            case "test" -> test();
            case "compare" -> {
                String alg1 = args[1];
                String alg2 = args[2];
                int n = Integer.parseInt(args[3]);
                int trials = Integer.parseInt(args[4]);
                compare(alg1, alg2, n, trials);
            }
            case "doubling" -> doubling(
                    Integer.parseInt(args[1]),
                    Integer.parseInt(args[2]),
                    Integer.parseInt(args[3])
            );
            default -> System.out.println("Verwendung: test | compare <alg1> <alg2> <N> <T> | doubling <startN> <maxN> <T>");
        }
    }

    private static void compare(String alg1, String alg2, int n, int trials) {
        // JIT-Warmup fuer beide Verfahren
        timeRandomInput(alg1, Math.min(n, 32_000), 10);
        timeRandomInput(alg2, Math.min(n, 32_000), 10);

        double t1 = timeRandomInput(alg1, n, trials);
        double t2 = timeRandomInput(alg2, n, trials);
        System.out.printf(Locale.US,
                "N=%d (%d Laeufe): %-9s = %7.2f ms | %-9s = %7.2f ms -> %s ist %.2f-mal so schnell wie %s%n",
                n, trials, alg1, t1 / trials, alg2, t2 / trials, alg1, t2 / t1, alg2);
    }

    private static void compareSummary(int n, int trials) {
        System.out.println("=== Direkte Laufzeitvergleiche (SortCompare) ===");
        compare("Quick3", "Quick", n, trials);
        compare("Quick5", "Quick", n, trials);
        compare("Quick11", "Quick", n, trials);
        compare("Merge3Opt", "Merge3", n, trials);
    }

    /** Verdoppelungstest fuer alle 6 Sortierverfahren. */
    static void doubling(int startN, int maxN, int trials) {
        System.out.println("=== Verdoppelungstest (ms pro Lauf / Ratio, Mittel ueber " + trials + " Laeufe) ===");
        for (String alg : ALGS) {
            timeRandomInput(alg, startN, 10); // JIT-Warmup
        }

        double[] prev = new double[ALGS.length];
        System.out.printf(Locale.US, "%9s", "N");
        for (String alg : ALGS) {
            System.out.printf(Locale.US, " %17s", alg);
        }
        System.out.println();

        for (int n = startN; n <= maxN; n *= 2) {
            System.out.printf(Locale.US, "%9d", n);
            for (int i = 0; i < ALGS.length; i++) {
                double avg = timeRandomInput(ALGS[i], n, trials) / trials;
                if (prev[i] == 0.0) {
                    System.out.printf(Locale.US, " %10.2f %6s", avg, "-");
                } else {
                    System.out.printf(Locale.US, " %10.2f %6.2f", avg, avg / prev[i]);
                }
                prev[i] = avg;
            }
            System.out.println();
        }
    }

    /** Korrektheitstests: leer, 1 Element, kleine Groessen, zufaellig, sortiert, umgekehrt, Duplikate. */
    static void test() {
        System.out.println("=== Korrektheitstests ===");
        int[] sizes = {0, 1, 2, 3, 4, 5, 7, 8, 10, 11, 12, 27, 100, 1_000, 10_000};
        for (String alg : ALGS) {
            for (int n : sizes) {
                for (int kind = 0; kind < 4; kind++) {
                    Double[] a = new Double[n];
                    for (int i = 0; i < n; i++) {
                        a[i] = switch (kind) {
                            case 0 -> RND.nextDouble();          // zufaellig
                            case 1 -> (double) i;                // sortiert
                            case 2 -> (double) (n - i);          // umgekehrt sortiert
                            default -> (double) RND.nextInt(5);  // viele Duplikate
                        };
                    }
                    Double[] expected = a.clone();
                    Arrays.sort(expected);
                    time(alg, a);
                    if (!Arrays.equals(a, expected)) {
                        throw new AssertionError(alg + " fehlgeschlagen bei n=" + n + ", kind=" + kind);
                    }
                }
            }
            System.out.println("  " + alg + ": OK");
        }

        // Stabilitaetstest fuer Merge3 und Merge3Opt
        for (String alg : new String[]{"Merge3", "Merge3Opt"}) {
            Pair[] pairs = new Pair[5_000];
            for (int i = 0; i < pairs.length; i++) {
                pairs[i] = new Pair(RND.nextInt(50), i);
            }
            if ("Merge3".equals(alg)) {
                Merge3.sort(pairs);
            } else {
                Merge3Opt.sort(pairs);
            }
            for (int i = 1; i < pairs.length; i++) {
                if (pairs[i - 1].key == pairs[i].key && pairs[i - 1].originalIndex > pairs[i].originalIndex) {
                    throw new AssertionError(alg + " ist nicht stabil!");
                }
            }
            System.out.println("  " + alg + ": stabil");
        }
    }

    private record Pair(int key, int originalIndex) implements Comparable<Pair> {
        @Override
        public int compareTo(Pair other) {
            return Integer.compare(this.key, other.key);
        }
    }
}
