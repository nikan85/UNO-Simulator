package org.example.uno.Model.entity.player;

import org.example.uno.Model.entity.card.Color;

public class PlayerAction {

    public enum ActionType {
        PLAY_CARD, DRAW, PASS, USE_MACHINE
    }

    private final ActionType type;
    private final int cardIndex;
    private final Color chosenColor;

    public PlayerAction(ActionType type, int cardIndex, Color chosenColor) {
        this.type = type;
        this.cardIndex = cardIndex;
        this.chosenColor = chosenColor;
    }

    public static PlayerAction play(int cardIndex, Color chosenColor) {
        return new PlayerAction(ActionType.PLAY_CARD, cardIndex, chosenColor);
    }
    public static PlayerAction draw() {
        return new PlayerAction(ActionType.DRAW, -1, Color.NONE);
    }
    public static PlayerAction pass() {
        return new PlayerAction(ActionType.PASS, -1, Color.NONE);
    }
    public static PlayerAction useMachine() {
        return new PlayerAction(ActionType.USE_MACHINE, -1, Color.NONE);
    }

    public ActionType getType() {
        return type;
    }

    public int getCardIndex() {
        return cardIndex;
    }

    public Color getChosenColor() {
        return chosenColor;
    }
}
