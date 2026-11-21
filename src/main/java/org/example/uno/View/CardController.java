package org.example.uno.View;

import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.example.uno.Model.entity.card.Card;
import org.example.uno.Model.entity.card.Color;

public class CardController {
    @FXML
    private AnchorPane rootPane;

    @FXML
    private AnchorPane numberPane;

    @FXML
    private AnchorPane reversePane;

    @FXML
    private AnchorPane skipPane;

    @FXML
    private AnchorPane wildFourPane;

    @FXML
    private AnchorPane wildPane;

    @FXML
    private AnchorPane wildTwoPane;

    @FXML
    private Text downNumber;

    @FXML
    private Text midNumber;

    @FXML
    private Text topNumber;

    private Runnable onCardClicked;

    public void setOnCardClicked(Runnable action) {
        this.onCardClicked = action;
    }

    public void setCardData(Card card) {
        switch (card.getType()) {
            case NUMBER:
                numberPane.setStyle(getCardColor(card));
                showPane(numberPane);
                topNumber.setText(Integer.toString(card.getValue()));
                downNumber.setText(Integer.toString(card.getValue()));
                midNumber.setText(Integer.toString(card.getValue()));
                break;
            case REVERSE:
                reversePane.setStyle(getCardColor(card));
                showPane(reversePane);
                break;
            case SKIP:
                skipPane.setStyle(getCardColor(card));
                showPane(skipPane);
                break;
            case WILD:
                showPane(wildPane);
                break;
            case WILD_DRAW_FOUR:
                showPane(wildFourPane);
                break;
            case DRAW_TWO:
                wildTwoPane.setStyle(getCardColor(card));
                showPane(wildTwoPane);
                break;
        }

        addHoverEffect();
    }
    private String getCardColor(Card card) {
        String gradient;

        if (card.getColor() == Color.YELLOW) {
            gradient = "linear-gradient(to bottom right, #F5D65C, #D99500)";
        } else if (card.getColor() == Color.BLUE) {
            gradient = "linear-gradient(to bottom right, #4199EC, #204BB8)";
        } else if (card.getColor() == Color.GREEN) {
            gradient = "linear-gradient(to bottom right, #35C995, #087451)";
        } else if (card.getColor() == Color.RED) {
            gradient = "linear-gradient(to bottom right, #EC5D75, #AD1742)";
        } else {
            gradient = "linear-gradient(to bottom right, #555555, #151515)";
        }

        return "-fx-background-color: " + gradient + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: black;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 20;";
    }
    private void addHoverEffect() {

        rootPane.setOnMouseEntered(e -> {
            rootPane.toFront();

            TranslateTransition animation =
                    new TranslateTransition(
                            Duration.millis(150), rootPane
                    );

            animation.setToY(-8);
            animation.play();
        });

        rootPane.setOnMouseExited(e -> {

            TranslateTransition animation =
                    new TranslateTransition(
                            Duration.millis(150), rootPane
                    );

            animation.setToY(0);
            animation.play();
        });

        rootPane.setOnMouseClicked(e -> {
            if(onCardClicked != null) {
                onCardClicked.run();
            }
        });
    }

    private void hideAllPanes() {
        numberPane.setVisible(false);
        reversePane.setVisible(false);
        skipPane.setVisible(false);
        wildFourPane.setVisible(false);
        wildPane.setVisible(false);
        wildTwoPane.setVisible(false);

        numberPane.setManaged(false);
        reversePane.setManaged(false);
        skipPane.setManaged(false);
        wildFourPane.setManaged(false);
        wildPane.setManaged(false);
        wildTwoPane.setManaged(false);
    }
    private void showPane(AnchorPane pane) {
        pane.setManaged(true);
        pane.setVisible(true);
    }
}
