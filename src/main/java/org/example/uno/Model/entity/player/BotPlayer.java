package org.example.uno.Model.entity.player;

import org.example.uno.Model.ds.Node;
import org.example.uno.Model.entity.card.Card;
import org.example.uno.Model.entity.card.CardType;
import org.example.uno.Model.entity.card.Color;

public class BotPlayer extends Player {
    private static final Color[] COLOR_PRIORITY = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW};
    private static final int STAGE_COLOR = 0;
    private static final int STAGE_WILD = 1;
    private static final int STAGE_WILD_DRAW_FOUR = 2;
    private static final int STAGE_COUNT = 3;

    public BotPlayer(int botnumber) {
        super(null, "Bot" + botnumber);
    }

    @Override
    public PlayerAction chooseAction(Card topCard, Color activeColor, int pendingPenalty, boolean waitingDrawDecision, boolean[] playable) {
        if(waitingDrawDecision) {
            return decideDrawCard(playable);
        }
        if(pendingPenalty > 0) {
            return answerPenalty(playable);
        }
        return chooseNormalMove(playable);
    }

    private PlayerAction decideDrawCard(boolean[] playable) {
        int last = getHandSize() - 1;
        if(!playable[last]) {
            return PlayerAction.pass();
        }
        return PlayerAction.play(last, colorFor(getHand().get(last)));
    }
    private Color colorFor(Card card) {
        if (card.getType() == CardType.WILD || card.getType() == CardType.WILD_DRAW_FOUR) {
            return chooseWildColor();
        }
        return Color.NONE;
    }
    public Color chooseWildColor() {
        int[] counts = new int[Color.values().length];
        Node<Card> node = getHand().getHead();
        while(node != null) {
            counts[node.getData().getColor().ordinal()]++;
            node = node.getNext();
        }
        Color best = COLOR_PRIORITY[0];
        for(Color color : COLOR_PRIORITY) {
            if(counts[color.ordinal()] > counts[best.ordinal()]) {
                best = color;
            }
        }
        return best;
    }

    public PlayerAction answerPenalty(boolean[] playable) {
        Node<Card> node = getHand().getHead();
        int index = 0;
        while(node != null) {
            Card card = node.getData();
            if(playable[index] && isDraw(card)) {
                return PlayerAction.play(index, colorFor(card));
            }
            node = node.getNext();
            index++;
        }
        return PlayerAction.draw();
    }
    private boolean isDraw(Card card) {
        return card.getType() == CardType.DRAW_TWO || card.getType() == CardType.WILD_DRAW_FOUR;
    }

    public PlayerAction chooseNormalMove(boolean[] playable) {
        for(int stage=0; stage < STAGE_COUNT; stage++) {
            int index = findPlayable(playable, stage);
            if(index != -1) {
                return PlayerAction.play(index, colorFor(getHand().get(index)));
            }

        }
        return PlayerAction.draw();
    }
    private int findPlayable(boolean[] playable, int stage) {
        Node<Card> node = getHand().getHead();
        int index = 0;
        while(node != null) {
            if(playable[index] && belongsToStage(node.getData(), stage)) {
                return index;
            }
            node = node.getNext();
            index++;
        }
        return -1;
    }
    private boolean belongsToStage(Card card, int stage) {
        switch (stage) {
            case STAGE_COLOR:
                return card.getType() != CardType.WILD && card.getType() != CardType.WILD_DRAW_FOUR;

            case STAGE_WILD:
                return card.getType() == CardType.WILD;

            default:
                return card.getType() == CardType.WILD_DRAW_FOUR;
        }
    }
}
