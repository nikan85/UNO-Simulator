package org.example.uno.View;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.uno.Controller.AccountManager;
import org.example.uno.Main;
import org.example.uno.Model.ds.DynamicArray;
import org.example.uno.Model.ds.Node;
import org.example.uno.Model.ds.SinglyLinkedList;
import org.example.uno.Model.entity.Account;
import org.example.uno.Model.entity.player.Player;

import java.io.IOException;

public class LeaderboardController {

    @FXML
    private VBox leaderbordVbox;

    @FXML
    void goBack(ActionEvent event) throws IOException {
            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("mainMenu.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Main.setScene(scene);
    }

    @FXML
    public void initialize() {
        loadLeaderboard();
    }

    private void loadLeaderboard() {
        leaderbordVbox.getChildren().clear();

        DynamicArray<Account> accounts = AccountManager.getInstance().getAccounts();
        SinglyLinkedList<Account> sortAccounts = new SinglyLinkedList<>();

        for(int i=0; i< accounts.size(); i++) {
            sortAccounts.addList(accounts.get(i));
        }

        sortAccounts.sort((a,b) -> Integer.compare(b.getTotalScore(), a.getTotalScore()));

        Node<Account> current = sortAccounts.getHead();
        int rank = 1;
        while(current != null && rank <= 6) {
            Account account = current.getData();

            HBox row = makeLeaderboardRow(account, rank);
            leaderbordVbox.getChildren().add(row);
            current = current.getNext();
            rank++;
        }
    }

    private HBox makeLeaderboardRow(Account account, int rank) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPrefWidth(793);
        row.setPrefHeight(50);
        row.setSpacing(90);

        Label nameLabel = new Label(account.getDisplayName());
        nameLabel.setPrefWidth(272); nameLabel.setPrefHeight(18);
        nameLabel.setAlignment(Pos.CENTER);
        nameLabel.setStyle("-fx-font-size: 23; -fx-font-weight: bold; -fx-text-fill: white");

        Label scoreLabel = new Label(String.valueOf(account.getTotalScore()));
        scoreLabel.setPrefWidth(107);
        scoreLabel.setAlignment(Pos.CENTER);
        scoreLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: white");

        Label winsLabel = new Label(String.valueOf(account.getWins()));
        scoreLabel.setPrefWidth(82);
        scoreLabel.setAlignment(Pos.CENTER);
        winsLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: white");

        Label gamesLabel = new Label(String.valueOf(account.getGamesPlayed()));
        scoreLabel.setPrefWidth(91);
        scoreLabel.setAlignment(Pos.CENTER);
        gamesLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: white");

        row.getChildren().addAll(nameLabel, scoreLabel, winsLabel, gamesLabel);

        return row;
    }
}
