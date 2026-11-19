package org.example.uno.Model.entity.player;

import org.example.uno.Model.entity.Account;
import org.example.uno.Model.entity.card.Card;
import org.example.uno.Model.entity.card.Color;

public class HumanPlayer extends Player {
    private PlayerAction pendingAction;

    public HumanPlayer(Account account) {
        super(account, account.getDisplayName());
    }
    public HumanPlayer(String name) {
        super(null, name);
    }

    @Override
    public PlayerAction chooseAction(Card topCard, Color activeColor, int pendingPenalty, boolean waitingDrawDecision, boolean[] playable) {
        if(pendingAction == null) {
            throw new IllegalStateException("view has not provide an action yet");
        }
        PlayerAction action = pendingAction;
        pendingAction = null;
        return action;
    }

    public void setNextAction(PlayerAction action) {
        this.pendingAction = action;
    }
}
