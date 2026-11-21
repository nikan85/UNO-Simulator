package org.example.uno.Controller;

import org.example.uno.Model.ds.CustomStack;
import org.example.uno.Model.ds.Node;
import org.example.uno.Model.ds.SinglyLinkedList;
import org.example.uno.Model.entity.card.Card;
import org.example.uno.Model.entity.card.CardType;
import org.example.uno.Model.entity.card.Color;
import org.example.uno.Model.entity.player.Player;
import org.example.uno.Model.entity.player.PlayerAction;

public class Round {
    private static final int HandSize = 7;

    private final TurnManager turns;
    private final RuleManager rules = new RuleManager();
    private final DiscardPile discardPile = new DiscardPile();
    private final CustomStack<Integer> penaltyStack = new CustomStack<>();
    private final Deck deck;
    private final DrawMachine drawMachine;

    private Color activeColor = Color.NONE;
    private int pendingPenalty = 0;
    private boolean waitingInitialColor = false;
    private boolean finished = false;
    private Player winner = null;
    private boolean waitingDrawnDecision = false;

    private Player pendingUnoPlayer = null;
    private CardType pendingUnoType = null;

    public Round(TurnManager turns) {
        this(turns, new DrawMachine());
    }

    public Round(TurnManager turns, DrawMachine drawMachine) {
        if (turns == null || turns.getPlayersCount() < 2) {
            throw new IllegalArgumentException("a round need at least 2 players");
        }
        if (drawMachine == null) {
            throw new IllegalArgumentException("drawMachine cant be null");
        }
        this.turns = turns;
        this.deck = new Deck(discardPile);
        this.drawMachine = drawMachine;
    }


    public void start() {
        deck.MakeDeck();
        Player[] players = turns.getPlayersFromCurrent();
        for(Player player : players) {
            player.setHand(new SinglyLinkedList<>());
            deck.dealingCard(player,HandSize);
        }
        Card first = deck.placeFirstCard();
        applyFirstCard(first);
    }
    private void applyFirstCard(Card first) {
        activeColor = first.getColor();
        switch (first.getType()) {
            case SKIP:
                turns.nextTurn();
                break;

            case REVERSE:
                if(turns.getPlayersCount() == 2) {
                    turns.nextTurn();
                } else {
                    turns.reverseDirection();
                }
                break;

            case DRAW_TWO:
                deck.dealingCard(turns.getCurrentPlayer(), 2);
                turns.nextTurn();
                break;

            case WILD:
                waitingInitialColor = true;
                break;

            default: break;
        }
    }

    public void chooseInitialColor(Color color) {
        if(!waitingInitialColor) {
            throw new IllegalArgumentException("no color choise needed");
        }
        if (color == null || color == Color.NONE) {
            throw new IllegalArgumentException("choose RED, YELLOW, GREEN or BLUE");
        }
        activeColor = color;
        waitingInitialColor = false;
    }



    public void playCard(int indx, Color chosenColor) {
        canAct();
        if(waitingDrawnDecision) {
            throw new IllegalStateException("you drew a card. use play drawn or passs");
        }
        playFromHand(indx, chosenColor);
    }
    private void playFromHand(int index, Color chosenColor) {
        Player player = turns.getCurrentPlayer();
        boolean playedDrawnCard = waitingDrawnDecision;
        if(index < 0 | index >= player.getHandSize()) {
            throw new IllegalArgumentException("no card at index " + index);
        }
        Card card = player.getHand().get(index);
        if(!rules.isValidPlay(card, getTopCard(), activeColor, player.getHand(), penaltyStack)) {
            throw new IllegalArgumentException("this card cant be played");
        }
        if(card.getType() == CardType.WILD || card.getType() == CardType.WILD_DRAW_FOUR) {
            if (chosenColor == null || chosenColor == Color.NONE) {
                throw new IllegalArgumentException("choose RED, YELLOW, GREEN or BLUE (-c <color>)");
            }
        }

        player.removeCard(index);
        waitingDrawnDecision = false;
        discardPile.push(card);
        applyCardEffect(card, chosenColor, player, !playedDrawnCard);
    }
    private void canAct() {
        if (finished) {
            throw new IllegalStateException("the round is finished");
        }
        if (waitingInitialColor) {
            throw new IllegalStateException("the starting Wild needs a color first");
        }
        if (pendingUnoPlayer != null) {
            throw new IllegalStateException("UNO must be declared or penalized first");
        }
    }
    private void applyCardEffect(Card card, Color chosenColor, Player player, boolean canUno) {
        if(card.getType() == CardType.WILD || card.getType() == CardType.WILD_DRAW_FOUR) {
            card.setColor(chosenColor);
            activeColor = chosenColor;
        } else {
            activeColor = card.getColor();
        }

        if(card.getType() == CardType.DRAW_TWO || card.getType() == CardType.WILD_DRAW_FOUR) {
            int value = rules.penaltyValue(card);
            penaltyStack.push(value);
            pendingPenalty += value;
        }

        if(player.hasEmptyHand()) {
            finished = true;
            winner = player;
            return;
        }

        if(canUno && player.getHandSize() == 1) {
            pendingUnoPlayer = player;
            pendingUnoType = card.getType();
            return;
        }

        if(card.getType() == CardType.SKIP) {
            turns.skipPlayer();
        } else if(card.getType() == CardType.REVERSE) {
            turns.applyReverse();
        } else {
            turns.nextTurn();
        }
    }

    public Card draw() {
        canAct();
        if(waitingDrawnDecision) {
            throw new IllegalStateException("you already drew. use play or pass");
        }
        Player player = turns.getCurrentPlayer();

        if(!penaltyStack.isEmpty()) {
            int total = sumPenalty(penaltyStack);
            pendingPenalty = 0;
            deck.dealingCard(player, total);
            turns.nextTurn();
            return null;
        }

        Card drawn = deck.drawCard();
        if(drawn == null) {
            turns.nextTurn();
            return null;
        }
        player.addCard(drawn);
        if(rules.isValidPlay(drawn, getTopCard(),activeColor, player.getHand(), penaltyStack)) {
            waitingDrawnDecision = true;
        } else {
            turns.nextTurn();
        }
        return drawn;
    }
    public void playDraw(Color chosenColor) {
        canAct();
        if(!waitingDrawnDecision) {
            throw new IllegalStateException("there is no drawn card top play");
        }
        Player player = turns.getCurrentPlayer();
        playFromHand(player.getHandSize() - 1, chosenColor);
    }
    private static int sumPenalty(CustomStack<Integer> stack) {
        if(stack.isEmpty()) return 0;

        return stack.pop() + sumPenalty(stack);
    }

    public int useDrawMachine() {
        canAct();
        if(waitingDrawnDecision) {
            throw new IllegalStateException("you already drew, play or pass");
        }
        if(penaltyStack.isEmpty()) {
            throw new IllegalStateException("draw machine is only for a pending penalty");
        }
        int lastCardValue = penaltyStack.peek();
        sumPenalty(penaltyStack);
        pendingPenalty = 0;

        int cards = drawMachine.roll(lastCardValue);
        deck.dealingCard(turns.getCurrentPlayer(), cards);
        turns.nextTurn();
        return cards;
    }

    public void pass() {
        canAct();
        if(!waitingDrawnDecision) {
            throw new IllegalStateException("you cant pass after draw a playeble card");
        }
        waitingDrawnDecision = false;
        turns.nextTurn();
    }

    public Card getTopCard() {
        return discardPile.peek();
    }

    public PlayerAction requestAction() {
        canAct();
        Player player = turns.getCurrentPlayer();
        return player.chooseAction(getTopCard(), activeColor, pendingPenalty, waitingDrawnDecision, buildPlayable(player));
    }
    private boolean[] buildPlayable(Player player) {
        boolean[] playable = new boolean[player.getHandSize()];
        Node<Card> node = player.getHand().getHead();
        int index = 0;
        while (node != null) {
            playable[index] = rules.isValidPlay(node.getData(), getTopCard(), activeColor, player.getHand(), penaltyStack);
            node = node.getNext();
            index++;
        }
        return playable;
    }

    public Card applyAction(PlayerAction action) {
        if(action == null) {
            throw new IllegalArgumentException("action cant be null");
        }
        switch (action.getType()) {
            case PLAY_CARD:
                if(waitingDrawnDecision) {
                    playDraw(action.getChosenColor());
                } else {
                    playCard(action.getCardIndex(), action.getChosenColor());
                }
                return null;
            case DRAW:
                return draw();
            case PASS:
                pass();
                return null;
            case USE_MACHINE:
                useDrawMachine();
                return null;
            default:
                throw new IllegalArgumentException("unknown action type");
        }
    }

    public boolean isFinished() {
        return finished;
    }

    public Player getWinner() {
        return winner;
    }

    public boolean isWaitingDrawnDecision() {
        return waitingDrawnDecision;
    }

    public boolean isWaitingInitialColor() {
        return waitingInitialColor;
    }

    public boolean isCardPlayable(int index) {
        Player player = turns.getCurrentPlayer();

        if(index < 0 || index >= player.getHandSize()) {
            return false;
        }

        if(waitingDrawnDecision && index != player.getHandSize() -1) {
            return false;
        }
        return buildPlayable(player)[index];
    }

    public boolean hasPendingPenalty() {
        return !penaltyStack.isEmpty();
    }

    public Color getActiveColor() {
        return activeColor;
    }

    public int getDrawPileSize() {
        return deck.remaining();
    }

    public void cheatGive(CardType type, Color color, int value) {
        if(finished) {
            throw new IllegalStateException("round is finished");
        }
        Card card;
        if(type == CardType.NUMBER) {
            card = new Card(color, value);
        } else if(type == CardType.WILD || type == CardType.WILD_DRAW_FOUR) {
            if(color != Color.NONE) {
                throw new IllegalArgumentException("wilds must be NONE color");
            }
            card = new Card(Color.NONE, type);
        } else {
            card = new Card(color, type);
        }
        turns.getCurrentPlayer().addCard(card);
    }
    public void cheatTop(CardType type, Color color, int value) {
        if (finished) {
            throw new IllegalStateException("Round is finished");
        }
        Card card;

        if (type == CardType.NUMBER) {
            card = new Card(color, value);
        } else if (type == CardType.WILD || type == CardType.WILD_DRAW_FOUR) {
            card = new Card(Color.NONE, type);
            card.setColor(color);
        } else {
            card = new Card(color, type);
        }
        discardPile.pop();
        discardPile.push(card);

        activeColor = color;
    }
    public void cheatEmptyDeck() {
        deck.cheatLeaveOneCard();
    }
    public void cheatWinRound() {
        Player current = turns.getCurrentPlayer();

        while (current.getHandSize() > 1) {
            current.removeCard(current.getHandSize() - 1);
        }

        waitingDrawnDecision = false;
        finished = true;
        winner = current;
    }

    public boolean hasPendingUno() {
        return pendingUnoPlayer != null;
    }
    public Player getPendingUnoPlayer() {
        return pendingUnoPlayer;
    }
    public void declareUno() {
        resolveUno(false);
    }
    public void missUno() {
        resolveUno(true);
    }

    private void resolveUno(boolean applyPenalty) {
        if(pendingUnoPlayer == null) {
            throw new IllegalStateException("there is no pending UNO");
        }

        Player player = pendingUnoPlayer;
        CardType type = pendingUnoType;

        pendingUnoPlayer = null;
        pendingUnoType = null;

        if(applyPenalty) {
            deck.dealingCard(player,2);
        }
        if(type == CardType.SKIP) {
            turns.skipPlayer();
        } else if(type == CardType.REVERSE) {
            turns.applyReverse();
        } else {
            turns.nextTurn();
        }
    }
}
