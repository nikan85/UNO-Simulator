package org.example.uno.Model.ds;

import java.util.Comparator;

public class SinglyLinkedList<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public SinglyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    public void addList(T data) {
        Node<T> node = new Node<>(data);

        if(head == null) {
            head = node;
            tail = node;
        } else {
            tail.setNext(node);
            tail = node;
        }
        size++;
    }

    public T removeAt(int index) {
        if(index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("index: " + index);
        }

        Node<T> removed;
        if(index == 0) {
            removed = head;
            head = head.getNext();
            if(head == null) {
                tail = null;
            }

        } else {
            Node<T> prev = nodeAt(index - 1);
            removed = prev.getNext();
            prev.setNext(removed.getNext());

            if(removed == tail) {
                tail = prev;
            }
        }
        removed.setNext(null);
        size--;
        return removed.getData();
    }

    public T get(int index) {
        if(index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("index: " + index);
        }

        return nodeAt(index).getData();
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public Node<T> getHead() {
        return head;
    }


    public void sort(Comparator<T> cmp) {
        if(size < 2) return;

        head = mergeSort(head, cmp);
        tail = findLast(head);
    }

    private Node<T> mergeSort(Node<T> first, Comparator<T> cmp) {
        if(first == null || first.getNext() == null) {
            return first;
        }

        Node<T> middle = findMiddle(first, first.getNext());
        Node<T> secondHalf = middle.getNext();
        middle.setNext(null);

        Node<T> left = mergeSort(first, cmp);
        Node<T> right = mergeSort(secondHalf, cmp);
        return merge(left, right, cmp);
    }

    private Node<T> findMiddle(Node<T> slow, Node<T> fast) {
        if(fast == null || fast.getNext() == null) {
            return slow;
        }
        return findMiddle(slow.getNext(), fast.getNext().getNext());
    }

    private Node<T> merge(Node<T> a, Node<T> b, Comparator<T> cmp) {
        if(a == null) {
            return b;
        }
        if(b == null) {
            return a;
        }
        if(cmp.compare(a.getData(), b.getData()) <= 0) {
            a.setNext(merge(a.getNext(), b, cmp));
            return a;
        } else {
            b.setNext(merge(a, b.getNext(), cmp));
            return b;
        }
    }

    private Node<T> findLast(Node<T> node) {
        if(node.getNext() == null) {
            return node;
        }
        return findLast(node.getNext());
    }


    private Node<T> nodeAt(int index) {
        Node<T> currnet = head;
        for(int i=0; i<index; i++) {
            currnet = currnet.getNext();
        }

        return currnet;
    }
}
