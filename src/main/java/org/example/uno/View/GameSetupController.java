package org.example.uno.View;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import org.example.uno.Controller.AccountManager;
import org.example.uno.Controller.CurrentAccount;
import org.example.uno.Controller.TurnManager;
import org.example.uno.Main;

import java.io.IOException;

public class GameSetupController {

    @FXML
    private Label botLabel;

    @FXML
    private Label playerLabel;

//    @FXML
//    private Label scoreLabel;

    @FXML
    void addBot(ActionEvent event) {
        if((botCount + playerCount) < 8) {
            botCount++;
            botLabel.setText(Integer.toString(botCount));
        }
    }

    @FXML
    void addPlayer(ActionEvent event) {
        if(((botCount + playerCount) < 8)) {
            playerCount++;
            playerLabel.setText(Integer.toString(playerCount));
        }
    }

//    @FXML
//    void addScore(ActionEvent event) {

//    }

    @FXML
    void minBot(ActionEvent event) {
        if(botCount > 0 && playerCount != 1) {
            botCount--;
            botLabel.setText(Integer.toString(botCount));
        }
    }

    @FXML
    void minPlayer(ActionEvent event) {
        if(playerCount > 1) {
            playerCount--;
            playerLabel.setText(Integer.toString(playerCount));
        }
    }


    TurnManager tm = TurnManager.getInstance();

    @FXML
    void submit(ActionEvent event) throws IOException {
        if(playerCount == 1) {
            tm.clearPlayers();
            tm.clearRealPlayerNames();
            tm.setRealPlayers(playerCount);
            tm.setBots(botCount);

            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("EndGameMode.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Main.setScene(scene);
        } else {

            tm.setRealPlayers(playerCount);
            tm.setBots(botCount);

            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("EnterNames.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Main.setScene(scene);
        }
    }

    @FXML
    void back(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("LoginMenu.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Main.setScene(scene);
    }

    private int playerCount = 1;
    private int botCount = 1;


    @FXML
    private Label name;

    @FXML
    public void initialize() {
        name.setText(CurrentAccount.getCurrentAccount().getDisplayName());
        playerLabel.setText(Integer.toString(playerCount));
        botLabel.setText(Integer.toString(botCount));
    }

}
