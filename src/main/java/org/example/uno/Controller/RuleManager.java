package org.example.uno.Controller;

import org.example.uno.Model.ds.CustomStack;
import org.example.uno.Model.ds.Node;
import org.example.uno.Model.ds.SinglyLinkedList;
import org.example.uno.Model.entity.card.Card;
import org.example.uno.Model.entity.card.CardType;
import org.example.uno.Model.entity.card.Color;

public class RuleManager {
    public boolean isValidPlay(Card card, Card topCard, Color activeColor, SinglyLinkedList<Card> hand, CustomStack<Integer> penaltyStack) {
        if(card == null || topCard == null || hand == null || penaltyStack == null) {
            throw new IllegalArgumentException("arguments cant be null");
        }

        if(!penaltyStack.isEmpty()) {
            return isDrawCard(card);
        }

        switch(card.getType()) {
            case WILD:
                return true;

            case WILD_DRAW_FOUR:
                return !hasColor(hand, activeColor);

            case NUMBER:
                return card.getColor() == activeColor || (topCard.getType() == CardType.NUMBER && card.getValue() == topCard.getValue());

            default:
                return card.getColor() == activeColor || card.getType() == topCard.getType();
        }
    }

    public boolean isDrawCard(Card card) {
        return card.getType() == CardType.DRAW_TWO || card.getType() == CardType.WILD_DRAW_FOUR;
    }

    private boolean hasColor(SinglyLinkedList<Card> hand, Color color) {
        Node<Card> node = hand.getHead();
        while(node != null) {
            if(node.getData().getColor() == color) return true;

            node = node.getNext();
        }
        return false;
    }

    public int penaltyValue(Card card) {
        if(card.getType() == CardType.DRAW_TWO) {
            return 2;
        } else if(card.getType() == CardType.WILD_DRAW_FOUR) {
            return 4;
        }
        return 0;
    }

    public boolean hasPlayebleCard(SinglyLinkedList<Card> hand, Card topCard, Color activeColor, CustomStack<Integer> penaltyStack) {
        Node<Card> node = hand.getHead();
        while(node != null) {
            if(isValidPlay(node.getData(), topCard, activeColor, hand, penaltyStack)) {
                return true;
            }
            node = node.getNext();
        }
        return false;
    }
}
