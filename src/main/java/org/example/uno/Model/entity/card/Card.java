package org.example.uno.Model.entity.card;

public class Card {
    private Color color;
    private CardType type;
    private int value;

    private static final int WILD_VALUE = 50;
    private static final int ACTION_VALUE = 20;

    public Card(Color color, int number) {
        if(color == null || color == Color.NONE) {
            throw new IllegalArgumentException("a number card needs a real color");
        }
        if(number < 0 || number > 9) {
            throw new IllegalArgumentException("number must be between 0 to 9 : " + number);
        }
        this.color = color;
        this.type = CardType.NUMBER;
        this.value = number;
    }

    public Card(Color color, CardType type) {
        if (type == null || type == CardType.NUMBER) {
            throw new IllegalArgumentException("Use Card(Color, int) for number cards");
        }
        if( type == CardType.WILD || type == CardType.WILD_DRAW_FOUR) {
            this.color = Color.NONE;
            this.value = WILD_VALUE;
        } else {
            if(color == null || color == Color.NONE) {
                throw new IllegalArgumentException(type + " needs a real color");
            }
            this.color = color;
            this.value = ACTION_VALUE;
        }
        this.type = type;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public CardType getType() {
        return type;
    }

    public int getValue() {
        return value;
    }
}
