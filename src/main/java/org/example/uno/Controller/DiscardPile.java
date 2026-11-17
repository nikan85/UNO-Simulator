package org.example.uno.Controller;

import org.example.uno.Model.ds.CustomStack;
import org.example.uno.Model.entity.card.Card;

public class DiscardPile {
    private final CustomStack<Card> stack = new CustomStack<>();

    public void push(Card card) {
        if(card == null) {
            throw new IllegalArgumentException("card cant be null");
        }
        stack.push(card);
    }

    public Card pop() {
        return stack.pop();
    }

    public Card peek() {
        return stack.peek();
    }

    public int size() {
        return stack.size();
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }
}
