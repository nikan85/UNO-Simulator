package org.example.uno.View;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.example.uno.Controller.*;
import org.example.uno.Main;
import org.example.uno.Model.entity.card.Card;

import org.example.uno.Model.entity.card.CardType;
import org.example.uno.Model.entity.card.Color;
import org.example.uno.Model.entity.player.BotPlayer;
import org.example.uno.Model.entity.player.HumanPlayer;
import org.example.uno.Model.entity.player.Player;
import org.example.uno.Model.entity.player.PlayerAction;

import java.io.IOException;
import java.util.List;

public class GameBoardController {

    @FXML
    private Pane myHandPane;
    @FXML
    private ScrollPane myHandScrollPane;

    @FXML
    private Pane playersPane;

    @FXML
    private AnchorPane exitMenu;

    @FXML
    private Pane topCardPane;
    @FXML
    private Label drawPileCountLabel;
    @FXML
    private ImageView passButton;
    @FXML
    private ImageView drawButton;

    @FXML
    private ImageView drawMachine;

    @FXML
    private Label activeColorLabel;

    @FXML
    private ImageView clockwise;

    @FXML
    private ImageView unclockwise;

    @FXML
    private Text winnerNameLabel;

    @FXML
    private AnchorPane winnerPane;

    @FXML
    private Text winnerScoreLabel;

    @FXML
    void backMenu(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("mainMenu.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Main.setScene(scene);
    }

    @FXML
    void contiue(ActionEvent event) {
        exitMenu.setVisible(false);
    }

    @FXML
    void exit(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("GameSetup.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Main.setScene(scene);
    }

    @FXML
    void pause(ActionEvent event) {
        exitMenu.setVisible(true);
    }

    @FXML
    void passTurn(MouseEvent event) {
        Player cur = tm.getCurrentPlayer();
        if(!(cur instanceof HumanPlayer)) return;

        HumanPlayer human = (HumanPlayer) cur;
        human.setNextAction(PlayerAction.pass());
        executeHumanAction();
    }

    @FXML
    void drawCard(MouseEvent event) {
        Player cur = tm.getCurrentPlayer();
        if(!(cur instanceof HumanPlayer)) return;

        if(round.isWaitingDrawnDecision()) return;

        HumanPlayer human = (HumanPlayer) cur;
        human.setNextAction(PlayerAction.draw());
        executeHumanAction();
    }

    @FXML
    void useDrawMachine(MouseEvent event) {
        Player current = tm.getCurrentPlayer();

        if(!(current instanceof HumanPlayer)) return;
        if(!round.hasPendingPenalty()) return;

        HumanPlayer human = (HumanPlayer) current;
        human.setNextAction(PlayerAction.useMachine());

        executeHumanAction();
    }


    private Round round;
    private final TurnManager tm = TurnManager.getInstance();
    private final ScoreManager scoreManager = new ScoreManager();
    private boolean recorded = false;
    private int roundPoints = 0;
    private Game game;

    @FXML
    public void initialize() throws IOException {
        mouseScroll();
        setupGame();
        refreshBoard();
        Platform.runLater(() -> {
            try {
                startTurn();
            } catch (IOException e) {
                showError(e.getMessage());
            }
        });
    }
    private void showMyHand() throws IOException {
        myHandPane.getChildren().clear();

        Player current = tm.getCurrentPlayer();

        if(!(current instanceof HumanPlayer)) {
            myHandScrollPane.setVisible(false);
            return;
        }
        myHandScrollPane.setVisible(true);

        int x = 0;
        for(int i=0; i<current.getHandSize(); i++) {
            final int cardIndex = i;
            Card card = current.getHand().get(i);

            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("Card.fxml"));
            Node node = fxmlLoader.load();

            CardController controller = fxmlLoader.getController();
            controller.setCardData(card);
            controller.setOnCardClicked(() -> handleCardClick(cardIndex));

            myHandPane.getChildren().add(node);
            node.setTranslateX(x);
            node.setLayoutX(25);
            node.setLayoutY(10);
            x += 80;
        }

        double contentWidth = Math.max(750, x + 119 + 25);
        myHandPane.setPrefWidth(contentWidth);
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
        tm.clearPlayers();
        creatPlayers();
        game = new Game(tm, scoreManager, GameSetting.isRoundMode(), GameSetting.getLimit());

        game.startGame();
        round = game.getCurrentRound();
    }

    private void showPlayers() {
        playersPane.getChildren().clear();

        Player[] players = tm.getPlayersInOrder();
        int totalPlayers = players.length;

        double centerX = 614;
        double centerY = 285;

        double radiusX = 450;
        double radiusY = 150;

        double anglePart = 360.0 / totalPlayers;
        Player currentPlayer = tm.getCurrentPlayer();

        for(int i=0; i< totalPlayers; i++) {
            Player player = players[i];

            double angle = 90 + i * anglePart;
            double radian = Math.toRadians(angle);

            double x = centerX + radiusX * Math.cos(radian);
            double y = centerY + radiusY * Math.sin(radian);

            boolean isCurrent = player==currentPlayer;

            VBox playerBox = new VBox(4);
            playerBox.setPrefSize(100, 56);
            playerBox.setAlignment(Pos.CENTER);

            Label nameLabel = new Label(player.getName());
            nameLabel.setMaxWidth(122);
            nameLabel.setAlignment(Pos.CENTER);
            nameLabel.setStyle(
                    "-fx-text-fill: white;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;"
            );
            Label cardsLabel = new Label(
                    player.getHandSize() + " Cards"
            );
            cardsLabel.setStyle(
                    "-fx-text-fill: #BFC9D4;" +
                            "-fx-font-size: 11px;"
            );
            playerBox.getChildren().addAll(
                    nameLabel,
                    cardsLabel
            );
            String borderColor = isCurrent
                    ? "#F5D65C"
                    : "rgba(255,255,255,0.25)";

            String shadow = isCurrent
                    ? "dropshadow(gaussian, rgba(245,214,92,0.45), 14, 0.3, 0, 0)"
                    : "dropshadow(gaussian, rgba(0,0,0,0.35), 8, 0.2, 0, 2)";

            playerBox.setStyle(
                    "-fx-background-color: rgba(15,22,32,0.90);" +
                            "-fx-background-radius: 12;" +
                            "-fx-border-color: " + borderColor + ";" +
                            "-fx-border-width: " + (isCurrent ? "2" : "1") + ";" +
                            "-fx-border-radius: 12;" +
                            "-fx-effect: " + shadow + ";"
            );

            playerBox.setLayoutX(x - 66);
            playerBox.setLayoutY(y - 28);

            playersPane.getChildren().add(playerBox);
        }
    }

    private void refreshBoard() throws IOException {
        showMyHand();
        showPlayers();
        showTopCard();
        updateActiveColorLabel();
        drawPileCountLabel.setText(String.valueOf(round.getDrawPileSize()));

        boolean waiting = round.isWaitingDrawnDecision();
        boolean humanTurn = tm.getCurrentPlayer() instanceof HumanPlayer;
        boolean showPass = waiting && humanTurn;
        boolean showMachine = humanTurn && round.hasPendingPenalty();
        boolean isClockWise = tm.isClockWise();
        passButton.setVisible(showPass);
        passButton.setManaged(showPass);
        drawButton.setDisable(waiting);
        drawMachine.setVisible(showMachine);
        drawMachine.setManaged(showMachine);
        clockwise.setVisible(isClockWise);
        unclockwise.setVisible(!isClockWise);
        clockwise.setManaged(isClockWise);
        unclockwise.setManaged(!isClockWise);
    }

    private void startTurn() throws IOException {
        if(round.isFinished()) {
            showWinner();
            return;
        }
        Player current = tm.getCurrentPlayer();
        refreshBoard();

        if(round.isWaitingInitialColor()) {
            Color color;
            if(current instanceof BotPlayer) {
                color = ((BotPlayer) current).chooseWildColor();
            } else {
                color = chooseColor();
            }

            if(color == null) return;

            round.chooseInitialColor(color);
        }

        if(current instanceof BotPlayer) {
            PauseTransition delay = new PauseTransition(Duration.millis(1800));
            delay.setOnFinished(e -> {
                try {

                    PlayerAction action = round.requestAction();

                    round.applyAction(action);

                    refreshBoard();

                    startTurn();

                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            });
            delay.play();
        } else {

            refreshBoard();
        }
    }

    private void showTopCard() throws IOException {
        topCardPane.getChildren().clear();
        Card topCard = round.getTopCard();

        if(topCard == null) return;

        FXMLLoader loader = new FXMLLoader(Main.class.getResource("Card.fxml"));
        Node node = loader.load();

        CardController controller = loader.getController();
        controller.setCardData(topCard);

        node.setMouseTransparent(true);
        topCardPane.getChildren().add(node);
    }

    private void handleCardClick(int index) {
        Player current = tm.getCurrentPlayer();

        if(!(current instanceof HumanPlayer)) {
            return;
        }
        if(!round.isCardPlayable(index)) {
            showError("you cant play this card");
            return;
        }
        Card selectedCard = current.getHand().get(index);
        Color chosenColor = Color.NONE;

        if(selectedCard.getType() == CardType.WILD || selectedCard.getType() == CardType.WILD_DRAW_FOUR) {
            chosenColor = chooseColor();
            if(chosenColor == null) return;
        }

        HumanPlayer human = (HumanPlayer) current;
        human.setNextAction(PlayerAction.play(index, chosenColor));
        executeHumanAction();
    }
    private void executeHumanAction() {
        try {

            PlayerAction action = round.requestAction();

            round.applyAction(action);

            refreshBoard();

            startTurn();

        } catch (Exception e) {

            showError(e.getMessage());

        }
    }
    private void showWinner() {
        game.finishRound();
        if(game.isFinished()) {
            showWinnerPane();
        } else {
            PauseTransition delay = new PauseTransition(Duration.seconds(1.5));

            delay.setOnFinished(event -> {
                try {
                    game.startNextRound();

                    round = game.getCurrentRound();

                    refreshBoard();
                    startTurn();

                } catch (Exception e) {
                    showError(e.getMessage());
                }
            });

            delay.play();
        }
    }
    private void showWinnerPane() {
        Player winner = game.getGameWinner();

        winnerNameLabel.setText(winner.getName());
        winnerScoreLabel.setText(Integer.toString(winner.getCurrentGameScore()));

        winnerPane.setVisible(true);
        winnerPane.setManaged(true);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Invalid Action");
        alert.setHeaderText("Action could not be completed");
        alert.setContentText(message);
        alert.show();
    }
    private Color chooseColor() {

        List<String> colors =
                List.of("RED", "BLUE", "GREEN", "YELLOW");

        ChoiceDialog<String> dialog =
                new ChoiceDialog<>("RED", colors);

        dialog.setTitle("Choose Color");

        dialog.setHeaderText("Select the next active color");

        dialog.setContentText("Color:");

        return dialog.showAndWait()
                .map(Color::valueOf)
                .orElse(null);
    }

    private void updateActiveColorLabel() {
        Color color = round.getActiveColor();

        switch (color) {
            case RED:
                activeColorLabel.setStyle("-fx-background-color: #EC5D75; -fx-border-color: black;  -fx-border-radius: 50%; -fx-background-radius: 50%");
                break;
            case YELLOW:
                activeColorLabel.setStyle("-fx-background-color: #F5D65C; -fx-border-color: black;  -fx-border-radius: 50%; -fx-background-radius: 50%");
                break;
            case GREEN:
                activeColorLabel.setStyle("-fx-background-color: #35C995; -fx-border-color: black;  -fx-border-radius: 50%; -fx-background-radius: 50%");
                break;
            case BLUE:
                activeColorLabel.setStyle("-fx-background-color: #4199EC; -fx-border-color: black;  -fx-border-radius: 50%; -fx-background-radius: 50%");
                break;
            default:
                activeColorLabel.setStyle("-fx-background-color: transparent; -fx-border-color: black;  -fx-border-radius: 50%; -fx-background-radius: 50%");
        }
    }

    private void mouseScroll() {
        myHandScrollPane.addEventFilter(ScrollEvent.SCROLL, event -> {

            double delta = event.getDeltaY();

            double newValue = myHandScrollPane.getHvalue()
                    - delta / 1000;

            newValue = Math.max(
                    myHandScrollPane.getHmin(),
                    Math.min(myHandScrollPane.getHmax(), newValue)
            );

            myHandScrollPane.setHvalue(newValue);

            event.consume();
        });
    }
}
