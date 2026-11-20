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
    private AnchorPane colorPane;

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
        String color = getCardColor(card);
        colorPane.setStyle(getCardColor(card));
        topNumber.setText(Integer.toString(card.getValue()));
        downNumber.setText(Integer.toString(card.getValue()));
        midNumber.setText(Integer.toString(card.getValue()));
        addHoverEffect();
    }
    private String getCardColor(Card card) {
        if(card.getColor() == Color.YELLOW) {
            return "-fx-background-color: #fedc00";
        } else if(card.getColor() == Color.BLUE) {
            return "-fx-background-color: #002fba";
        } else if(card.getColor() == Color.GREEN) {
            return "-fx-background-color: #039614";
        } else if(card.getColor() == Color.RED) {
            return "-fx-background-color: #b00404";
        } else {
            return "-fx-background-color: #000000";
        }
    }
    private void addHoverEffect() {

        colorPane.setOnMouseEntered(e -> {

            TranslateTransition animation =
                    new TranslateTransition(
                            Duration.millis(150), colorPane
                    );

            animation.setToY(-30);
            animation.play();
        });

        colorPane.setOnMouseExited(e -> {

            TranslateTransition animation =
                    new TranslateTransition(
                            Duration.millis(150), colorPane
                    );

            animation.setToY(0);
            animation.play();
        });

        colorPane.setOnMouseClicked(e -> {
            if(onCardClicked != null) {
                onCardClicked.run();
            }
        });
    }
}
