package org.example.uno.Controller;

import org.example.uno.Model.entity.Account;

public class CurrentAccount {
    private static Account currentAccount;

    public static void login(Account account) {
        currentAccount = account;
    }

    public static void logout() {
        currentAccount = null;
    }

    public static Account getCurrentAccount() {
        return currentAccount;
    }

    public static boolean isLoggedIn() {
        return currentAccount != null;
    }
}
