package org.example.uno.Controller;

import org.example.uno.Model.ds.CustomQueue;
import org.example.uno.Model.ds.CustomStack;
import org.example.uno.Model.entity.card.Card;
import org.example.uno.Model.entity.card.CardType;
import org.example.uno.Model.entity.card.Color;
import org.example.uno.Model.entity.player.Player;

import java.util.Random;

public class Deck {
    private final CustomQueue<Card> drawQueue = new CustomQueue<>();
    private final DiscardPile discardPile;
    private final Random random;
    private static final Color[] COLORS = {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE};

    public Deck(DiscardPile discardPile) {
        this(discardPile, new Random());
    }
    public Deck(DiscardPile discardPile, Random random) {
        if(discardPile == null || random == null) {
            throw new IllegalArgumentException("discardpile and random cant be null");
        }
        this.discardPile = discardPile;
        this.random = random;
    }

    public void MakeDeck() {
        while(!drawQueue.isEmpty()) {
            drawQueue.dequeue();
        }
        Card[] cards = buildCards();
        shuffle(cards);

        for(Card card : cards) {
            drawQueue.enqueue(card);
        }
    }
    private Card[] buildCards() {
        Card[] cards = new Card[108];
        int n = 0;
        for(Color color : COLORS) {
            cards[n++] = new Card(color,0);
            for(int i=1; i<=9; i++) {
                cards[n++] = new Card(color, i);
                cards[n++] = new Card(color, i);
            }
            for(int i=0; i<2; i++) {
                cards[n++] = new Card(color, CardType.SKIP);
                cards[n++] = new Card(color, CardType.REVERSE);
                cards[n++] = new Card(color, CardType.DRAW_TWO);
            }
        }
        for(int i=0; i<4; i++) {
            cards[n++] = new Card(Color.NONE, CardType.WILD);
            cards[n++] = new Card(Color.NONE, CardType.WILD_DRAW_FOUR);
        }
        return cards;
    }
    private void shuffle(Card[] cards) {
        for(int i = cards.length -1; i>0; i--) {
            int j = random.nextInt(i+1);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
    }

    public Card placeFirstCard() {
        Card card = drawCard();
        while(card != null && card.getType() == CardType.WILD_DRAW_FOUR) {
            shuffleCard(card);
            card = drawCard();
        }
        if(card != null) {
            discardPile.push(card);
        }
        return card;
    }

    public void dealingCard(Player player, int count) {
        for(int i=0; i<count; i++) {
            Card card = drawCard();
            if(card == null) {
                return;
            }
            player.addCard(card);
        }
    }

    public Card drawCard() {
        if(drawQueue.isEmpty()) {
            remakeDeck();
        }
        if(drawQueue.isEmpty()) return null;

        return drawQueue.dequeue();
    }
    public void remakeDeck() {
        if(discardPile.size() <= 1) return;

        Card topCard  = discardPile.pop();

        Card[] cards = new Card[discardPile.size()];

        for(int i=0; i<cards.length; i++) {
            cards[i] = discardPile.pop();
            if(cards[i].getType() == CardType.WILD || cards[i].getType() == CardType.WILD_DRAW_FOUR) {
                cards[i].setColor(Color.NONE);
            }
        }

        shuffle(cards);
        for(Card card : cards) {
            drawQueue.enqueue(card);
        }

        discardPile.push(topCard);
    }

    private void shuffleCard(Card card) {
        Card[] cards = new Card[drawQueue.size() +1];
        for(int i=0; i<cards.length -1; i++) {
            cards[i] = drawQueue.dequeue();
        }
        cards[cards.length - 1] = card;
        shuffle(cards);

        for(Card c : cards) {
            drawQueue.enqueue(c);
        }
    }

    public int remaining() {
        return drawQueue.size();
    }

    public void cheatLeaveOneCard() {
        while(drawQueue.size() > 1) {
            drawQueue.dequeue();
        }
    }
}
