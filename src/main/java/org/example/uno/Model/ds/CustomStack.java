package org.example.uno.Model.ds;

import java.util.NoSuchElementException;

public class CustomStack<T> {
    private Node<T> top;
    private int size;

    public CustomStack() {
        top = null;
        size = 0;
    }

    public void push(T item) {
        Node<T> node = new Node<>(item);
        node.setNext(top);
        top = node;
        size++;
    }

    public T pop() {
        if(top == null) {
            throw new NoSuchElementException("Stack is empty");
        }
        Node<T> removed = top;
        top = top.getNext();
        removed.setNext(null);
        size--;
        return removed.getData();
    }

    public T peek() {
        if (top == null) {
            throw new NoSuchElementException("Stack is empty");
        }
        return top.getData();
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
