package ad2.a;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Aufgabe 2.A1.5 – Funktionstests a) bis h) fuer DoublyLinkedList (und DoublyLinkedListFast). */
public class DoublyLinkedListTest {

    public static void main(String[] args) {
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        System.out.println("Start (leer):           " + list + " | size=" + list.size());

        // a) Einfuegen am Ende, am Anfang und in der Mitte
        list.add("B");          // Ende
        list.add("C");          // Ende
        list.add(0, "A");       // Anfang
        list.add("E");          // Ende
        list.add(3, "D");       // Mitte
        System.out.println("a) Nach Einfuegen:      " + list + " | size=" + list.size());
        check(list.equals(List.of("A", "B", "C", "D", "E")), "a");

        // b) Wert an einem Index aendern
        String oldValue = list.set(2, "X");
        System.out.println("b) Nach set(2, \"X\"):    " + list + " | alter Wert=" + oldValue);
        check("C".equals(oldValue) && "X".equals(list.get(2)), "b");

        // c) Loeschen am Anfang, am Ende und in der Mitte
        list.remove(0);                  // Anfang
        list.remove(list.size() - 1);    // Ende
        list.remove(1);                  // Mitte
        System.out.println("c) Nach Loeschen:       " + list + " | size=" + list.size());
        check(list.equals(List.of("B", "D")), "c");

        // d) Vollstaendiges Loeschen mit clear()
        list.clear();
        System.out.println("d) Nach clear():        " + list + " | size=" + list.size() + " | isEmpty=" + list.isEmpty());
        check(list.isEmpty() && list.size() == 0, "d");

        // Neu befuellen fuer e) bis g)
        list.add("rot");
        list.add("gruen");
        list.add("blau");
        list.add("gelb");

        // e) Iteration per for-each
        System.out.print("e) Iteration (for-each): ");
        for (String s : list) {
            System.out.print(s + " ");
        }
        System.out.println();

        // f) Stream auf der Liste
        System.out.print("f) Stream:               ");
        list.stream().forEach(s -> System.out.print(s + " "));
        System.out.println();

        // g) Umwandlung in ein Array
        Object[] objArray = list.toArray();
        String[] strArray = list.toArray(new String[0]);
        System.out.println("g) toArray():            " + Arrays.toString(objArray));
        check(Arrays.equals(strArray, new String[]{"rot", "gruen", "blau", "gelb"}), "g");

        // h) Menge (Set) und ArrayList per Kopier-Konstruktor umwandeln
        Set<Integer> menge = new TreeSet<>(Set.of(5, 3, 9, 1));
        List<Integer> arrayList = new ArrayList<>(List.of(10, 20, 30));
        DoublyLinkedList<Integer> fromSet = new DoublyLinkedList<>(menge);
        DoublyLinkedList<Integer> fromArrayList = new DoublyLinkedList<>(arrayList);
        System.out.println("h) Aus Set:              " + fromSet);
        System.out.println("h) Aus ArrayList:        " + fromArrayList);
        check(fromSet.equals(List.of(1, 3, 5, 9)), "h-set");
        check(fromArrayList.equals(arrayList), "h-arraylist");

        // Pruefung DoublyLinkedListFast
        DoublyLinkedListFast<Integer> fast = new DoublyLinkedListFast<>(arrayList);
        fast.add(0, 5);
        fast.add(2, 15);
        fast.set(0, 1);
        fast.remove(fast.size() - 1);
        List<Integer> iterated = new ArrayList<>();
        for (Integer x : fast) {
            iterated.add(x);
        }
        check(iterated.equals(List.of(1, 10, 15, 20)), "fast");
        System.out.println("DoublyLinkedListFast:    " + fast);

        System.out.println("\nAlle Tests erfolgreich bestanden.");
    }

    private static void check(boolean condition, String testName) {
        if (!condition) {
            throw new AssertionError("Test fehlgeschlagen: " + testName);
        }
    }
}
