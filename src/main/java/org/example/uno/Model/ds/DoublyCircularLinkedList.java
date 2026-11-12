package org.example.uno.Model.ds;

public class DoublyCircularLinkedList<T> {
    private DoublyNode<T> head;
    private int size;

    public DoublyCircularLinkedList() {
        head = null;
        size = 0;
    }

    public DoublyNode<T> addList(T player) {

        DoublyNode<T> node = new DoublyNode<>(player);
        if(head == null) {
            node.setNext(node);
            node.setPrev(node);
            head = node;
        } else {
            DoublyNode<T> last = head.getPrev();
            last.setNext(node);
            node.setPrev(last);
            node.setNext(head);
            head.setPrev(node);
        }
        size++;
        return node;
    }

    public T remove(DoublyNode<T> node) {
        if(node == null || size == 0) {
            throw new IllegalArgumentException("Nothing to remove");
        }

        if(size == 1) {
            head = null;
        } else {
            node.getPrev().setNext(node.getNext());
            node.getNext().setPrev(node.getPrev());
            if(node == head) {
                head = node.getNext();
            }
        }
        size--;
        return node.getPlayer();
    }

    public DoublyNode<T> getHead() {
        return head;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
