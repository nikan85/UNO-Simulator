package org.example.uno.Controller;

import org.example.uno.Model.entity.Account;
import org.example.uno.Model.entity.player.Player;

public class Game {
    private final TurnManager turns;
    private final ScoreManager scoreManager;
    private Round currentRound;
    private final boolean roundMode;
    private final int limit;
    private int roundsPlayed = 0;
    private boolean isFinished = false;
    private Player gameWinner;
    private boolean roundProcessed = false;

    public Game(TurnManager turns, ScoreManager scoreManager, boolean roundMode, int limit) {
        if (turns == null || scoreManager == null) {
            throw new IllegalArgumentException("Managers cannot be null");
        }

        if (limit <= 0) {
            throw new IllegalArgumentException("Target limit must be positive");
        }

        this.turns = turns;
        this.scoreManager = scoreManager;
        this.roundMode = roundMode;
        this.limit = limit;
    }

    public void startGame() {
        if(turns.getPlayersCount() < 2) {
            throw new IllegalStateException("at least 2 players must play");
        }
        roundsPlayed = 0;
        isFinished = false;
        roundProcessed = false;
        gameWinner = null;

        startNextRound();
    }

    public void startNextRound() {
        if (isFinished) {
            throw new IllegalStateException("Game is already finished");
        }
        if (currentRound != null && !roundProcessed) {
            throw new IllegalStateException("Current round has not been processed");
        }

        if (currentRound != null) {
            turns.nextTurn();
        }
        currentRound = new Round(turns);
        currentRound.start();

        roundProcessed = false;
    }

    public int finishRound() {
        if (currentRound == null || !currentRound.isFinished()) {
            throw new IllegalStateException("Current round is not finished");
        }
        if(roundProcessed) {
            throw new IllegalStateException("Round has already been processed");
        }
        Player roundWinner = currentRound.getWinner();
        int roundPoints = scoreManager.scoreRound(turns.getPlayersFromCurrent(), roundWinner);
        roundsPlayed++;
        roundProcessed = true;

        checkGameFinished(roundWinner);

        return roundPoints;
    }

    private void checkGameFinished(Player roundWinner) {
        if(roundMode) {
            if(roundsPlayed >= limit) {
                gameWinner = findMaxScorePlayer(turns.getPlayersFromCurrent(), 0, null);
                finishGame();
            }
        } else {
            if(roundWinner.getCurrentGameScore() >= limit) {
                gameWinner = roundWinner;
                finishGame();
            }
        }
    }

    private Player findMaxScorePlayer(Player[] players, int index, Player bestPlayer) {
        if(index == players.length) return bestPlayer;

        Player current = players[index];

        if(bestPlayer == null || current.getCurrentGameScore() > bestPlayer.getCurrentGameScore()) {
            bestPlayer = current;
        }
        return findMaxScorePlayer(players, index+1,bestPlayer);
    }
    private void finishGame() {
        isFinished = true;

        Player[] players = turns.getPlayersFromCurrent();
        for(Player player : players) {
            Account account = player.getAccount();
            if(account != null) {
                account.increaseGamesPlayed();
            }
        }

        Account winnerAccount = gameWinner.getAccount();
        if(winnerAccount != null) {
            winnerAccount.increaseWins();
        }
    }

    public Round getCurrentRound() {
        return currentRound;
    }
    public boolean isFinished() {
        return isFinished;
    }
    public Player getGameWinner() {
        return gameWinner;
    }
}
