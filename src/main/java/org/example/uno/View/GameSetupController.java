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
//        if(scoreCount < 1000) {
//            scoreCount += 500;
//            if(scoreCount == 0) {
//                scoreLabel.setText("100");
//            } else {
//                scoreLabel.setText(Integer.toString(scoreCount));
//            }
//        }
//    }

    @FXML
    void minBot(ActionEvent event) {
        if(botCount > 0) {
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

//    @FXML
//    void minScore(ActionEvent event) {
//        if(scoreCount > 0) {
//            scoreCount -= 500;
//            if(scoreCount == 0) {
//                scoreLabel.setText("100");
//            } else {
//                scoreLabel.setText(Integer.toString(scoreCount));
//            }
//        }
//    }


    TurnManager tm = TurnManager.getInstance();

    @FXML
    void submit(ActionEvent event) throws IOException {
        if(playerCount == 1) {
            tm.setRealPlayers(playerCount);
            tm.setBots(botCount);
            //دیگه صفحه اینترنیم رو لود نکنه و مستقفیم بره صفحه بعد بعدی
        }
        tm.setRealPlayers(playerCount);
        tm.setBots(botCount);

        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("EnterNames.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Main.setScene(scene);
    }

    @FXML
    void back(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("LoginMenu.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Main.setScene(scene);
    }

    private int playerCount = 1;
    private int botCount = 1;
    private int scoreCount = 0;


    @FXML
    private Label name;

    @FXML
    public void initialize() {
        name.setText(CurrentAccount.getCurrentAccount().getDisplayName());
        playerLabel.setText(Integer.toString(playerCount));
        botLabel.setText(Integer.toString(botCount));
//        scoreLabel.setText("100");
    }

}
