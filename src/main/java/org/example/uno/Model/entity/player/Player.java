package org.example.uno.Model.entity.player;

import org.example.uno.Model.ds.SinglyLinkedList;
import org.example.uno.Model.entity.Account;
import org.example.uno.Model.entity.card.Card;
import org.example.uno.Model.entity.card.Color;

public abstract class Player {
    private Account account;
    private String name;
    private SinglyLinkedList<Card> hand;
    private SinglyLinkedList<Integer> roundScores;
    private int currentGameScore;

    public Player(Account account, String name) {
        this.account = account;
        this.name = name;
        this.hand = new SinglyLinkedList<>();
        this.roundScores = new SinglyLinkedList<>();
        this.currentGameScore = 0;
    }

    public abstract PlayerAction chooseAction(Card topCard, Color activeColor, int pendingPenalty, boolean waitingDrawDecision, boolean[] playeble);


    public Account getAccount() {
        return account;
    }

    public String getName() {
        return name;
    }

    public SinglyLinkedList<Card> getHand() {
        return hand;
    }

    public void setHand(SinglyLinkedList<Card> hand) {
        this.hand = hand;
    }

    public SinglyLinkedList<Integer> getRoundScores() {
        return roundScores;
    }

    public int getCurrentGameScore() {
        return currentGameScore;
    }

    public void addCard(Card card) {
        hand.addList(card);
    }
    public Card removeCard(int index) {
        return hand.removeAt(index);
    }
    public int getHandSize() {
        return hand.size();
    }
    public boolean hasEmptyHand() {
        return hand.isEmpty();
    }

    public void addRoundScore(int points) {
        roundScores.addList(points);
        currentGameScore += points;
    }
}
