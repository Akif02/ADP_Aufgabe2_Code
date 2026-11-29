package ad2.a;

import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Aufgabe 2.A2 – Verdoppelungstest mit gemittelten Laufzeiten fuer das Iterieren
 * ueber die gesamte Liste (DoublyLinkedList, java.util.LinkedList, DoublyLinkedListFast).
 *
 * Aufruf:
 *   java ad2.a.DoublingTestList                       -> fuehrt alle 3 Vergleiche aus
 *   java ad2.a.DoublingTestList <dll|java|fast> <startN> <maxN>
 */
public class DoublingTestList {

    private static long sink; // verhindert Dead-Code-Elimination durch den JIT

    /**
     * Misst die gemittelte Laufzeit in ms fuer EINE vollstaendige Iteration ueber
     * eine Liste der Groesse n. Der Aufbau der Liste wird nicht mitgemessen.
     */
    public static double timeTrial(Supplier<List<Integer>> factory, int n, int runs) {
        List<Integer> list = factory.get();
        for (int i = 0; i < n; i++) {
            list.add(i);
        }

        long totalNanos = 0;
        for (int r = 0; r < runs; r++) {
            long start = System.nanoTime();
            long sum = 0;
            for (Integer x : list) {
                sum += x;
            }
            totalNanos += System.nanoTime() - start;
            sink += sum;
        }
        return (totalNanos / (double) runs) / 1e6;
    }

    public static void runDoublingTest(String label, Supplier<List<Integer>> factory,
                                       int startN, int maxN, int runs) {
        // JIT-Warmup vor der eigentlichen Messung
        int warmupN = Math.min(startN, 10_000);
        for (int w = 0; w < 5; w++) {
            timeTrial(factory, warmupN, Math.max(runs, 20));
        }

        System.out.println("=== " + label + " (Mittel ueber " + runs + " Durchlaeufe) ===");
        System.out.printf(Locale.US, "%10s %12s %8s %10s%n", "N", "T(N) [ms]", "Ratio", "b=log2(R)");

        double prev = timeTrial(factory, startN, runs);
        System.out.printf(Locale.US, "%10d %12.3f %8s %10s%n", startN, prev, "-", "-");

        for (int n = 2 * startN; n <= maxN; n *= 2) {
            double time = timeTrial(factory, n, runs);
            double ratio = time / prev;
            double b = Math.log(ratio) / Math.log(2.0);
            System.out.printf(Locale.US, "%10d %12.3f %8.2f %10.2f%n", n, time, ratio, b);
            prev = time;
        }
        System.out.println();
    }

    public static void main(String[] args) {
        if (args.length >= 1) {
            String which = args[0];
            int startN = args.length > 1 ? Integer.parseInt(args[1]) : 1000;
            int maxN = args.length > 2 ? Integer.parseInt(args[2]) : 32_000;
            int runs = args.length > 3 ? Integer.parseInt(args[3]) : 5;
            switch (which) {
                case "java" -> runDoublingTest("java.util.LinkedList", LinkedList::new, startN, maxN, runs);
                case "fast" -> runDoublingTest("DoublyLinkedListFast", DoublyLinkedListFast::new, startN, maxN, runs);
                default -> runDoublingTest("DoublyLinkedList (2.A1)", DoublyLinkedList::new, startN, maxN, runs);
            }
        } else {
            runDoublingTest("DoublyLinkedList (2.A1)", DoublyLinkedList::new, 1_000, 32_000, 5);
            runDoublingTest("java.util.LinkedList", LinkedList::new, 50_000, 1_600_000, 20);
            runDoublingTest("DoublyLinkedListFast (2.A2.5)", DoublyLinkedListFast::new, 50_000, 1_600_000, 20);
        }
        if (sink == 42) {
            System.out.println();
        }
    }
}
