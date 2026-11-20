package org.example.uno.Controller;

import org.example.uno.Model.ds.Node;
import org.example.uno.Model.entity.Account;
import org.example.uno.Model.entity.card.Card;
import org.example.uno.Model.entity.player.Player;

public class ScoreManager {
    public int calculateHandScore(Node<Card> node) {
        if(node == null) return 0;

        return node.getData().getValue() + calculateHandScore(node.getNext());
    }

    private int calculateLoserScore(Player[] players, int indx, Player winner) {
        if(indx == players.length) return 0;

        Player player = players[indx];
        if(player == winner) {
            return calculateLoserScore(players, indx+1, winner);
        }

        int playerScore = calculateHandScore(player.getHand().getHead());
        return playerScore + calculateLoserScore(players, indx + 1, winner);
    }

    private void recordRoundScores(Player[] players, int indx, Player winner, int totalScore) {
        if(indx == players.length) {
            return;
        }

        Player player = players[indx];
        if(player == winner) {
            player.addRoundScore(totalScore);
        } else {
            player.addRoundScore(0);
        }

        recordRoundScores(players, indx + 1, winner, totalScore);
    }

    public int scoreRound(Player[] players, Player winner) {
        if(players == null || winner == null) {
            throw new IllegalArgumentException("player or winner cant be null");
        }

        int total = calculateLoserScore(players, 0, winner);
        recordRoundScores(players, 0, winner, total);

        Account account = winner.getAccount();
        if(account != null) {
            account.addScore(total);
        }
        return total;
    }
}
