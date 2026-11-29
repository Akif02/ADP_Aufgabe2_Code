package ad2.a;

import java.util.AbstractList;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Aufgabe 2.A2.5 – Verbesserte doppelt verkettete Liste.
 *
 * Optimierungen gegenueber DoublyLinkedList:
 * 1. Eigener Iterator: merkt sich den aktuellen Node und laeuft ueber next in O(1)
 *    pro Schritt weiter -> gesamte Iteration in O(N) statt O(N^2).
 * 2. getNode(int): startet von head oder tail, je nachdem welche Seite naeher liegt
 *    -> maximal N/2 Schritte statt N.
 */
public class DoublyLinkedListFast<E> extends AbstractList<E> {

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

    private final Node head;
    private final Node tail;
    private int size;

    public DoublyLinkedListFast() {
        head = new Node(null, null, null);
        tail = new Node(null, head, null);
        head.next = tail;
        size = 0;
    }

    public DoublyLinkedListFast(Collection<? extends E> c) {
        this();
        for (E element : c) {
            add(element);
        }
    }

    /** Sucht von der naeheren Seite (head oder tail) aus. */
    private Node getNode(int index) {
        Node current;
        if (index < size / 2) {
            current = head.next;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
        } else {
            current = tail.prev;
            for (int i = size - 1; i > index; i--) {
                current = current.prev;
            }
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

    private E unlink(Node node) {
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
        return unlink(getNode(index));
    }

    /** Direkter Knoten-Iterator: O(1) pro Schritt, O(N) fuer vollstaendige Iteration. */
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node current = head.next;
            private Node lastReturned = null;
            private int expectedModCount = modCount;

            @Override
            public boolean hasNext() {
                return current != tail;
            }

            @Override
            public E next() {
                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException();
                }
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                lastReturned = current;
                current = current.next;
                return lastReturned.item;
            }

            @Override
            public void remove() {
                if (lastReturned == null) {
                    throw new IllegalStateException();
                }
                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException();
                }
                unlink(lastReturned);
                lastReturned = null;
                expectedModCount = modCount;
            }
        };
    }
}
