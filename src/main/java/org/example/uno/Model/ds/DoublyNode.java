package org.example.uno.Model.ds;

public class DoublyNode<T> {
    private T player;
    private DoublyNode<T> next;
    private DoublyNode<T> prev;

    public DoublyNode(T player) {
        this.player = player;
        this.next = null;
        this.prev = null;
    }

    public T getPlayer() {
        return player;
    }

    public void setPlayer(T player) {
        this.player = player;
    }

    public DoublyNode<T> getNext() {
        return next;
    }

    public void setNext(DoublyNode<T> next) {
        this.next = next;
    }

    public DoublyNode<T> getPrev() {
        return prev;
    }

    public void setPrev(DoublyNode<T> prev) {
        this.prev = prev;
    }
}
