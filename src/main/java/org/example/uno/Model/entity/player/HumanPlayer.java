package org.example.uno.Model.entity.player;

import org.example.uno.Model.entity.Account;

public class HumanPlayer extends Player {
    public HumanPlayer(Account account) {
        super(account, account.getDisplayName());
    }
}
