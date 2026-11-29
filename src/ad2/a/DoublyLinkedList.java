package ad2.a;

import java.util.AbstractList;
import java.util.Collection;

/**
 * Aufgabe 2.A1 – Doppelt verkettete Liste mit Waechterknoten (head und tail).
 *
 * Minimal notwendige Methoden fuer eine modifizierbare Liste (AbstractList):
 * - size() und get(int)      : abstrakt in AbstractList
 * - set(int, E)              : Aendern eines Elements
 * - add(int, E)              : Einfuegen eines Elements
 * - remove(int)              : Loeschen eines Elements
 *
 * Alle weiteren Methoden (add(E), clear(), iterator(), stream(), toArray(), ...)
 * werden von AbstractList / AbstractCollection geerbt.
 */
public class DoublyLinkedList<E> extends AbstractList<E> {

    private class Node {
        E item;
        Node prev;
        Node next;

        Node(E item, Node prev, Node next) {
            this.item = item;
            this.prev = prev;
            this.next = next;
        }
    }

    private final Node head; // Waechter am Anfang (item == null)
    private final Node tail; // Waechter am Ende   (item == null)
    private int size;

    /** Erzeugt eine leere Liste, die nur aus den beiden Waechterknoten besteht. */
    public DoublyLinkedList() {
        head = new Node(null, null, null);
        tail = new Node(null, head, null);
        head.next = tail;
        size = 0;
    }

    /** Verallgemeinerter Kopier-Konstruktor fuer beliebige Collections. */
    public DoublyLinkedList(Collection<? extends E> c) {
        this();
        for (E element : c) {
            add(element);
        }
    }

    private Node getNode(int index) {
        Node current = head.next;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current;
    }

    private void checkElementIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    private void checkPositionIndex(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public E get(int index) {
        checkElementIndex(index);
        return getNode(index).item;
    }

    @Override
    public E set(int index, E element) {
        checkElementIndex(index);
        Node node = getNode(index);
        E oldItem = node.item;
        node.item = element;
        return oldItem;
    }

    @Override
    public void add(int index, E element) {
        checkPositionIndex(index);
        Node succ = (index == size) ? tail : getNode(index);
        Node pred = succ.prev;
        Node newNode = new Node(element, pred, succ);
        pred.next = newNode;
        succ.prev = newNode;
        size++;
        modCount++;
    }

    @Override
    public E remove(int index) {
        checkElementIndex(index);
        Node node = getNode(index);
        node.prev.next = node.next;
        node.next.prev = node.prev;
        E oldItem = node.item;
        node.item = null;
        node.prev = null;
        node.next = null;
        size--;
        modCount++;
        return oldItem;
    }
}
