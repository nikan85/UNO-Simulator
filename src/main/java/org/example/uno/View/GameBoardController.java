package org.example.uno.View;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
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
import java.util.Optional;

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
    private AnchorPane roundSummaryPane;

    @FXML
    private Label roundWinnerLabel;

    @FXML
    private Label roundPointsLabel;

    @FXML
    private VBox roundScoreboard;

    @FXML
    private Button unoBTN;

    @FXML
    private Label unoTimerLabel;

    @FXML
    void backMenu(ActionEvent event) throws IOException {
        hideUnoButton();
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
        hideUnoButton();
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
        if (round.hasPendingUno()) {
            return;
        }
        if(!(cur instanceof HumanPlayer)) return;

        HumanPlayer human = (HumanPlayer) cur;
        human.setNextAction(PlayerAction.pass());
        executeHumanAction();
    }

    @FXML
    void drawCard(MouseEvent event) {
        Player cur = tm.getCurrentPlayer();
        if (round.hasPendingUno()) {
            return;
        }
        if(!(cur instanceof HumanPlayer)) return;

        if(round.isWaitingDrawnDecision()) return;

        HumanPlayer human = (HumanPlayer) cur;
        human.setNextAction(PlayerAction.draw());
        executeHumanAction();
    }

    @FXML
    void useDrawMachine(MouseEvent event) {
        Player current = tm.getCurrentPlayer();

        if (round.hasPendingUno()) {
            return;
        }
        if(!(current instanceof HumanPlayer)) return;
        if(!round.hasPendingPenalty()) return;

        HumanPlayer human = (HumanPlayer) current;
        human.setNextAction(PlayerAction.useMachine());

        executeHumanAction();
    }

    private PauseTransition unoTimer;
    private Timeline unoColorAnimation;
    private ScaleTransition unoPulseAnimation;
    private int unoSecondsRemaining;

    @FXML
    void doUno(ActionEvent event) {
        try {
            if (!round.hasPendingUno()) return;
            hideUnoButton();
            round.declareUno();
            showSuccess("UNO! Successfully declared.");

            refreshBoard();
            startTurn();

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
    private void showUnoButton() {
        unoBTN.setVisible(true);
        unoBTN.setManaged(true);
        unoBTN.setOpacity(0);
        unoBTN.setScaleX(0.7);
        unoBTN.setScaleY(0.7);

        FadeTransition fade = new FadeTransition(
                Duration.millis(250), unoBTN
        );

        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
        DropShadow glow = new DropShadow();
        glow.setColor(javafx.scene.paint.Color.YELLOW);
        glow.setRadius(25);
        glow.setSpread(0.5);

        unoBTN.setEffect(glow);
        unoTimerLabel.setVisible(true);
        unoTimerLabel.setManaged(true);

        unoSecondsRemaining = 5;
        unoTimerLabel.setText("5");
        unoPulseAnimation = new ScaleTransition(
                Duration.millis(350), unoBTN
        );

        unoPulseAnimation.setFromX(1.0);
        unoPulseAnimation.setFromY(1.0);
        unoPulseAnimation.setToX(1.12);
        unoPulseAnimation.setToY(1.12);
        unoPulseAnimation.setAutoReverse(true);
        unoPulseAnimation.setCycleCount(Animation.INDEFINITE);
        unoPulseAnimation.play();

        unoColorAnimation = new Timeline(
                new KeyFrame(Duration.ZERO, e ->
                        unoBTN.setStyle("-fx-background-color: #E52D43; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-size: 27px; " +
                                "-fx-font-weight: bold; " +
                                "-fx-background-radius: 30; " +
                                "-fx-border-color: #F5D65C; " +
                                "-fx-border-width: 3; " +
                                "-fx-border-radius: 30;")),

                new KeyFrame(Duration.millis(300), e ->
                        unoBTN.setStyle("-fx-background-color: #F5D65C; " +
                                "-fx-text-fill: #21151B; " +
                                "-fx-font-size: 27px; " +
                                "-fx-font-weight: bold; " +
                                "-fx-background-radius: 30; " +
                                "-fx-border-color: white; " +
                                "-fx-border-width: 3; " +
                                "-fx-border-radius: 30;")),

                new KeyFrame(Duration.millis(600), e ->
                        unoBTN.setStyle("-fx-background-color: #2589E8; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-size: 27px; " +
                                "-fx-font-weight: bold; " +
                                "-fx-background-radius: 30; " +
                                "-fx-border-color: #F5D65C; " +
                                "-fx-border-width: 3; " +
                                "-fx-border-radius: 30;")),

                new KeyFrame(Duration.millis(900), e ->
                        unoBTN.setStyle("-fx-background-color: #29A65A; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-size: 27px; " +
                                "-fx-font-weight: bold; " +
                                "-fx-background-radius: 30; " +
                                "-fx-border-color: white; " +
                                "-fx-border-width: 3; " +
                                "-fx-border-radius: 30;"))
        );
        unoColorAnimation.setCycleCount(Animation.INDEFINITE);
        unoColorAnimation.play();

        unoTimer = new PauseTransition(Duration.seconds(1));

        unoTimer.setOnFinished(e -> {
            unoSecondsRemaining--;

            if (unoSecondsRemaining > 0) {
                unoTimerLabel.setText(
                        String.valueOf(unoSecondsRemaining)
                );
                unoTimer.playFromStart();

            } else {
                unoMissed();
            }
        });
        unoTimer.play();
    }
    private void hideUnoButton() {
        if (unoTimer != null) {
            unoTimer.stop();
        }
        if (unoColorAnimation != null) {
            unoColorAnimation.stop();
        }
        if (unoPulseAnimation != null) {
            unoPulseAnimation.stop();
        }
        unoBTN.setScaleX(1);
        unoBTN.setScaleY(1);

        unoBTN.setVisible(false);
        unoBTN.setManaged(false);

        unoTimerLabel.setVisible(false);
        unoTimerLabel.setManaged(false);
    }
    private void unoMissed() {
        try {
            hideUnoButton();
            round.missUno();
            showError("Time's up! 2 cards penalty.");
            refreshBoard();
            startTurn();

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void nextRound(ActionEvent event) {
        try {
            roundSummaryPane.setVisible(false);
            roundSummaryPane.setManaged(false);

            game.startNextRound();
            round = game.getCurrentRound();

            refreshBoard();
            startTurn();

        } catch (Exception e) {
            showError(e.getMessage());
        }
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

        current.getHand().sort((a ,b) -> {
            int colorCompare = Integer.compare(getColorOrder(a.getColor()), getColorOrder(b.getColor()));
            if(colorCompare != 0) return colorCompare;

            int typeCompare = Integer.compare(getTypeOrder(a.getType()), getTypeOrder(b.getType()));
            if(typeCompare != 0) return typeCompare;

            return Integer.compare(a.getValue(), b.getValue());
        });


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
        boolean unoPending = round.hasPendingUno();
        passButton.setVisible(showPass);
        passButton.setManaged(showPass);
        drawMachine.setVisible(showMachine);
        drawMachine.setManaged(showMachine);
        clockwise.setVisible(isClockWise);
        unclockwise.setVisible(!isClockWise);
        clockwise.setManaged(isClockWise);
        unclockwise.setManaged(!isClockWise);
        drawButton.setDisable(waiting || unoPending);
        passButton.setDisable(unoPending);
        drawMachine.setDisable(unoPending);
    }

    private void startTurn() throws IOException {
        if(round.isFinished()) {
            showWinner();
            return;
        }
        if (round.hasPendingUno()) {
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
                    if (round.hasPendingUno()) {
                        Player pending = round.getPendingUnoPlayer();

                        if (pending instanceof BotPlayer) {
                            round.declareUno();
                        }
                    }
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
        if (round.hasPendingUno()) {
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

            if (round.hasPendingUno()) {
                Player pending = round.getPendingUnoPlayer();

                if (pending instanceof BotPlayer) {
                    round.declareUno();
                    refreshBoard();
                    startTurn();
                } else {
                    showUnoButton();
                }
                return;
            }
            startTurn();

        } catch (Exception e) {

            showError(e.getMessage());

        }
    }
    private void showWinner() {
        roundPoints = game.finishRound();

        if (game.isFinished()) {
            showWinnerPane();
        } else {
            showRoundSummary();
        }
    }
    private void showRoundSummary() {

        Player winner = round.getWinner();

        roundWinnerLabel.setText(
                winner.getName() + " WINS!"
        );

        roundPointsLabel.setText(
                "+" + roundPoints + " POINTS"
        );

        roundScoreboard.getChildren().clear();

        Player[] players = tm.getPlayersFromCurrent();

        for (Player player : players) {

            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10));

            row.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.08);" +
                            "-fx-background-radius: 10;"
            );

            Label name = new Label(player.getName());

            name.setStyle(
                    "-fx-text-fill: white;" +
                            "-fx-font-size: 15px;" +
                            "-fx-font-weight: bold;"
            );

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label score = new Label(
                    player.getCurrentGameScore() + " pts"
            );

            score.setStyle(
                    "-fx-text-fill: #F5D65C;" +
                            "-fx-font-size: 15px;" +
                            "-fx-font-weight: bold;"
            );

            row.getChildren().addAll(name, spacer, score);

            roundScoreboard.getChildren().add(row);
        }

        roundSummaryPane.setVisible(true);
        roundSummaryPane.setManaged(true);
    }
    private void showWinnerPane() {
        Player winner = game.getGameWinner();

        winnerNameLabel.setText(winner.getName());
        winnerScoreLabel.setText(
                Integer.toString(winner.getCurrentGameScore())
        );

        roundSummaryPane.setVisible(false);
        roundSummaryPane.setManaged(false);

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

    private int getColorOrder(Color color) {
        switch (color) {
            case RED: return 0;
            case YELLOW: return 1;
            case GREEN: return 2;
            case BLUE: return 3;
            case NONE: return 4;
            default: return 5;
        }
    }

    private int getTypeOrder(CardType type) {
        switch (type) {
            case NUMBER: return 0;
            case SKIP: return 1;
            case REVERSE: return 2;
            case DRAW_TWO: return 3;
            case WILD: return 4;
            case WILD_DRAW_FOUR: return 5;
            default: return 6;
        }
    }

    @FXML
    private void openCheatMenu(ActionEvent event) {
        if (round.hasPendingUno()) {
            return;
        }
        List<String> cheats = List.of(
                "Give Card",
                "Change Top",
                "Empty Deck",
                "Win Round"
        );

        ChoiceDialog<String> dialog =
                new ChoiceDialog<>("Give Card", cheats);

        dialog.setTitle("UNO Cheats");
        dialog.setHeaderText("Choose a cheat code");
        dialog.setContentText("Available cheats:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty()) {
            return;
        }

        try {

            switch (result.get()) {

                case "Give Card":
                    askForCheatCard(false);
                    break;

                case "Change Top":
                    askForCheatCard(true);
                    break;

                case "Empty Deck":

                    if (confirmCheat("Leave only one card in DrawPile?")) {
                        round.cheatEmptyDeck();
                        refreshBoard();
                        showSuccess("DrawPile now contains only one card.");
                    }
                    break;

                case "Win Round":

                    if (confirmCheat("Finish this round for the current player?")) {
                        round.cheatWinRound();
                        showWinner();
                    }
                    break;
            }

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
    private void askForCheatCard(boolean topCard) {

        // Step 1: Choose card type
        CardType type = chooseCardType();

        if (type == null) {
            return;
        }

        // Step 2: Choose color
        Color color;

        if (type == CardType.WILD ||
                type == CardType.WILD_DRAW_FOUR) {

            if (topCard) {
                // Wild card on table needs an active color
                color = chooseCardColor(false);
            } else {
                // Wild card in hand has NONE color
                color = Color.NONE;
            }

        } else {
            color = chooseCardColor(false);
        }

        if (color == null) {
            return;
        }

        // Step 3: Choose number if necessary
        int value = 0;

        if (type == CardType.NUMBER) {

            Integer selectedNumber = chooseCardNumber();

            if (selectedNumber == null) {
                return;
            }

            value = selectedNumber;
        }

        // Execute cheat
        try {

            if (topCard) {
                round.cheatTop(type, color, value);
            } else {
                round.cheatGive(type, color, value);
            }

            refreshBoard();

            showSuccess("Cheat executed successfully!");

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
    private boolean confirmCheat(String message) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Confirm Cheat");
        alert.setHeaderText("Are you sure?");
        alert.setContentText(message);

        Optional<ButtonType> result = alert.showAndWait();

        return result.isPresent() &&
                result.get() == ButtonType.OK;
    }
    private void showSuccess(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Cheat");
        alert.setHeaderText("Success!");
        alert.setContentText(message);

        alert.show();
    }
    private CardType chooseCardType() {

        List<CardType> types = List.of(
                CardType.NUMBER,
                CardType.SKIP,
                CardType.REVERSE,
                CardType.DRAW_TWO,
                CardType.WILD,
                CardType.WILD_DRAW_FOUR
        );

        ChoiceDialog<CardType> dialog =
                new ChoiceDialog<>(CardType.NUMBER, types);

        dialog.setTitle("Choose Card Type");
        dialog.setHeaderText("Select the type of card");
        dialog.setContentText("Card Type:");

        return dialog.showAndWait().orElse(null);
    }
    private Integer chooseCardNumber() {

        List<Integer> numbers = List.of(
                0, 1, 2, 3, 4, 5, 6, 7, 8, 9
        );

        ChoiceDialog<Integer> dialog =
                new ChoiceDialog<>(0, numbers);

        dialog.setTitle("Choose Number");
        dialog.setHeaderText("Select the number of the card");
        dialog.setContentText("Number:");

        return dialog.showAndWait().orElse(null);
    }
    private Color chooseCardColor(boolean allowNone) {

        List<Color> colors;

        if (allowNone) {
            colors = List.of(
                    Color.RED,
                    Color.BLUE,
                    Color.GREEN,
                    Color.YELLOW,
                    Color.NONE
            );
        } else {
            colors = List.of(
                    Color.RED,
                    Color.BLUE,
                    Color.GREEN,
                    Color.YELLOW
            );
        }

        ChoiceDialog<Color> dialog =
                new ChoiceDialog<>(colors.get(0), colors);

        dialog.setTitle("Choose Card Color");
        dialog.setHeaderText("Select the card color");
        dialog.setContentText("Color:");

        return dialog.showAndWait().orElse(null);
    }
}
