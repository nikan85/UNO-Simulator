package org.example.uno.Model.ds;

import java.util.NoSuchElementException;

public class CustomQueue<T> {
    private Node<T> front;
    private Node<T> rear;
    private int size;

    public CustomQueue() {
        front = null;
        rear = null;
        size = 0;
    }

    public void enqueue(T item) {
        Node<T> node = new Node<>(item);
        if(rear == null) {
            front = node;
            rear = node;
        } else {
            rear.setNext(node);
            rear = node;
        }
        size++;
    }

    public T dequeue() {
        if(front == null) {
            throw new NoSuchElementException("Queue is empty");
        }

        Node<T> removed = front;
        front = front.getNext();
        if(front == null) {
            rear = null;
        }
        removed.setNext(null);
        size--;
        return removed.getData();
    }

    public T peek() {
        if (front == null) {
            throw new NoSuchElementException("Queue is empty");
        }
        return front.getData();
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
