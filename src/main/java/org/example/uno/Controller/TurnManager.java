package org.example.uno.Controller;

import org.example.uno.Model.ds.DoublyCircularLinkedList;
import org.example.uno.Model.ds.DoublyNode;
import org.example.uno.Model.entity.player.Player;

public class TurnManager {

    private static TurnManager instance;
    public static TurnManager getInstance() {
        if(instance == null){
            instance = new TurnManager();
        }
        return instance;
    }

    private final DoublyCircularLinkedList<Player> players = new DoublyCircularLinkedList<>();
    private DoublyNode<Player> current;
    private boolean isClockWise = true;

    private int realPlayers = 0;
    private int bots = 0;

    public void addPlayer(Player p) {
        if(p == null) {
            throw new IllegalArgumentException("player cant be null");
        }
        DoublyNode<Player> node = players.addList(p);
        if(current == null) {
            current = node;
        }
    }

    public Player getCurrentPlayer() {
        if (current == null) {
            throw new IllegalStateException("no players in the game");
        }
        return current.getPlayer();
    }

    public Player peekNextPlayer() {
        if (current == null) {
            throw new IllegalStateException("no players in the game");
        }
        if(isClockWise) {
            return current.getNext().getPlayer();
        } else {
            return current.getPrev().getPlayer();
        }
    }

    public void reverseDirection() {
        isClockWise = !isClockWise;
    }

    public void advanceTurn(int steps) {
        if (current == null) {
            throw new IllegalStateException("no players in the game");
        }
        if(steps < 0) {
            throw new IllegalArgumentException("steps cant be negative");
        }

        int newStep = steps % players.size();
        for(int i=0; i<newStep; i++) {
            if(isClockWise) {
                current = current.getNext();
            } else {
                current = current.getPrev();
            }
        }
    }

    public void skipPlayer() {
        advanceTurn(2);
    }

    public Player[] getPlayersFromCurrent() {
        if (current == null) {
            throw new IllegalStateException("no players in the game");
        }
        Player[] result = new Player[players.size()];
        DoublyNode<Player> node = current;
        for(int i=0; i<result.length; i++) {
            result[i] = node.getPlayer();
            node = node.getNext();
        }
        return result;
    }

    public void applyReverse() {
        if (current == null) {
            throw new IllegalStateException("no players in the game");
        }
        if(players.size() == 2) {
            advanceTurn(2);
        } else {
            reverseDirection();
            advanceTurn(1);
        }
    }

    public void nextTurn() {
        advanceTurn(1);
    }

    public boolean isClockWise() {
        return isClockWise;
    }

    public int getPlayersCount() {
        return players.size();
    }

    public int getRealPlayers() {
        return realPlayers;
    }
    public void setRealPlayers(int realPlayers) {
        this.realPlayers = realPlayers;
    }
    public int getBots() {
        return bots;
    }
    public void setBots(int bots) {
        this.bots = bots;
    }
}
