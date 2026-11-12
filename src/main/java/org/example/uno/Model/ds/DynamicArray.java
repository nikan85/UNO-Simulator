package org.example.uno.Model.ds;

public class DynamicArray<T> {
    private static final int CAPACITY = 10;

    private T[] data;
    private int size;

    public DynamicArray() {
        this(CAPACITY);
    }
    public DynamicArray(int initialCap) {
        if(initialCap <= 0) {
            throw new IllegalArgumentException("capacity must be positive!");
        }
        data = (T[]) new Object[initialCap];
        size = 0;
    }

    public void add(T item) {
        if(size == data.length) {
            resize();
        }

        data[size] = item;
        size++;
    }

    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index);
        }
        return data[index];
    }

    public void set(int index, T item) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index);
        }
        data[index] = item;
    }

    public void swap(int i, int j) {
        if (i < 0 || i >= size) {
            throw new IndexOutOfBoundsException("Index: " + i);
        }
        if (j < 0 || j >= size) {
            throw new IndexOutOfBoundsException("Index: " + j);
        }

        T temp = data[i];
        data[i] = data[j];
        data[j] = temp;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }


    private void resize() {
        T[] bigger = (T[]) new Object[data.length  *2];
        for(int i=0; i<size; i++) {
            bigger[i] = data[i];
        }
        data = bigger;
    }
}
