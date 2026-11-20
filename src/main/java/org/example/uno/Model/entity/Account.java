package org.example.uno.Model.entity;

public class Account {
    private String username;
    private String password;
    private String displayName;
    private int totalScore;
    private int gamesPlayed;
    private int wins;

    public Account(String username, String password, String displayName) {
        this.username = username;
        this.password = password;
        this.displayName = displayName;
        this.totalScore = 0;
        this.gamesPlayed = 0;
        this.wins = 0;
    }

    public void addScore(int points) {
        if(points < 0) {
            throw new IllegalArgumentException("points cant be negative");
        }
        totalScore += points;
    }
    public void increaseGamesPlayed() {
        gamesPlayed++;
    }
    public void increaseWins() {
        wins++;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public int getWins() {
        return wins;
    }
}
