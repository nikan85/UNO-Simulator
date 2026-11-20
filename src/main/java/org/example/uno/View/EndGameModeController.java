package org.example.uno.View;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Circle;
import org.example.uno.Controller.GameSetting;
import org.example.uno.Main;

import java.io.IOException;

public class EndGameModeController {

    @FXML
    private Circle activeRound;

    @FXML
    private Circle activeScore;

    @FXML
    private Label roundLabel;

    @FXML
    private Label scoreLabel;

    @FXML
    void addRound(ActionEvent event) {
        if(isActiveRound) {
            if(roundCount < 5) {
                roundCount++;
                roundLabel.setText(Integer.toString(roundCount));
            }
        }
    }

    @FXML
    void minRound(ActionEvent event) {
        if(isActiveRound) {
            if(roundCount > 1) {
                roundCount--;
                roundLabel.setText(Integer.toString(roundCount));
            }
        }
    }

    @FXML
    void addScore(ActionEvent event) {
        if(!isActiveRound) {
            if(scoreCount < 500) {
                scoreCount = 500;
            } else if(scoreCount < 1000) {
                scoreCount = 1000;
            }

            scoreLabel.setText(Integer.toString(scoreCount));
        }
    }

    @FXML
    void minScore(ActionEvent event) {
        if (!isActiveRound) {
            if (scoreCount > 500) {
                scoreCount = 500;
            } else if (scoreCount > 100) {
                scoreCount = 100;
            }

            scoreLabel.setText(Integer.toString(scoreCount));
        }
    }

    @FXML
    void submit(ActionEvent event) throws IOException {
        int limit;
        if(isActiveRound) {
            limit = roundCount;
        } else {
            limit = scoreCount;
        }
        System.out.println("Mode: " + isActiveRound);
        System.out.println("Limit: " + (isActiveRound ? roundCount : scoreCount));
        GameSetting.setSettings(isActiveRound, limit);

        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("GameBoard.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Main.setScene(scene);
    }

    @FXML
    void back(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("GameSetup.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Main.setScene(scene);
    }

    @FXML
    void activeRound(MouseEvent event) {
        if(!isActiveRound) {
            activeRound.setOpacity(1);
            activeScore.setOpacity(0);
            isActiveRound = true;
        }
    }

    @FXML
    void activeScore(MouseEvent event) {
        if(isActiveRound) {
            activeRound.setOpacity(0);
            activeScore.setOpacity(1);
            isActiveRound = false;
        }
    }

    private boolean isActiveRound = true;
    private int scoreCount = 100;
    private int roundCount = 1;

    @FXML
    public void initialize() {
        activeRound.setOpacity(1);
        activeScore.setOpacity(0);
        scoreLabel.setText("100");
        roundLabel.setText(Integer.toString(roundCount));
    }
}