package org.example.uno.View;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import org.example.uno.Controller.CurrentAccount;
import org.example.uno.Controller.Round;
import org.example.uno.Controller.TurnManager;
import org.example.uno.Main;
import org.example.uno.Model.entity.card.Card;

import org.example.uno.Model.entity.player.BotPlayer;
import org.example.uno.Model.entity.player.HumanPlayer;
import org.example.uno.Model.entity.player.Player;

import java.io.IOException;

public class GameBoardController {

    @FXML
    private Pane myHandPane;

    @FXML
    private Pane playersPane;

    private Round round;
    private final TurnManager tm = TurnManager.getInstance();
    private Player myPlayer;
    private Player[] gamePlayers;


    @FXML
    public void initialize() throws IOException {
        setupGame();
        showMyHand();
        showPlayers();
    }
    private void showMyHand() throws IOException {
        myHandPane.getChildren().clear();

        int x = 0;
        for(int i=0; i<myPlayer.getHandSize(); i++) {
            Card card = myPlayer.getHand().get(i);

            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("Card.fxml"));
            Node node = fxmlLoader.load();

            CardController controller = fxmlLoader.getController();
            controller.setCardData(card);

            myHandPane.getChildren().add(node);
            node.setTranslateX(x);
            node.setLayoutX(25);
            node.setLayoutY(10);
            x += 70;
        }
    }

    private void creatPlayers() {
        tm.addPlayer(new HumanPlayer(CurrentAccount.getCurrentAccount()));

        for(int i=0; i<tm.getRealPlayerNamesCount(); i++) {
            String name = tm.getRealPlayerName(i);
            tm.addPlayer(new HumanPlayer(name));
        }

        for(int i=1; i<=tm.getBots(); i++) {
            tm.addPlayer(new BotPlayer(i));
        }
    }

    private void setupGame() {
        creatPlayers();
        gamePlayers = tm.getPlayersFromCurrent();
        myPlayer = gamePlayers[0];

        round = new Round(tm);
        round.start();
    }

    private void showPlayers() {
        playersPane.getChildren().clear();

        int totalPlayers = gamePlayers.length;

        double centerX = 614;
        double centerY = 290;

        double radiusX = 400;
        double radiusY = 170;

        double anglePart = 360.0 / totalPlayers;
        double myAngle = 90;

        for(int i=0; i< totalPlayers; i++) {
            Player player = gamePlayers[i];

            double angle;
            if(i == 0) {
                angle = myAngle;
            } else {
                angle = myAngle + i * anglePart;
            }
            double radian = Math.toRadians(angle);

            double x = centerX + radiusX * Math.cos(radian);
            double y = centerY + radiusY * Math.sin(radian);

            Label playerLabel = new Label(player.getName() + "\n" + player.getHandSize() + " Cards");

            playerLabel.setPrefSize(160,65);
            playerLabel.setAlignment(Pos.CENTER);

            playerLabel.setStyle("-fx-background-color: rgba(0,0,0,0.75);" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 17px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 15;"
            );

            playerLabel.setLayoutX(x - 80);
            playerLabel.setLayoutY(y - 32);

            playersPane.getChildren().add(playerLabel);
        }
    }

}
