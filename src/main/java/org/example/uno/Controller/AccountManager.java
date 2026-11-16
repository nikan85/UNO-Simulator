package org.example.uno.Controller;

import org.example.uno.Model.ds.DynamicArray;
import org.example.uno.Model.entity.Account;

public class AccountManager {
    private static AccountManager instance;
    public static AccountManager getInstance() {
        if(instance == null){
            instance = new AccountManager();
        }
        return instance;
    }

    private DynamicArray<Account> accounts = new DynamicArray<>();

    public Account register(String username, String password, String displayName)  {

        String user = triming(username);
        String pass = triming(password);
        String displayname = triming(displayName);

        if(user.isEmpty()) {
            throw new IllegalArgumentException("username cant be empty!");
        }
        if(findByUsername(user) != null) {
            throw new IllegalArgumentException("this user has been existed!");
        }
        if(pass.length() < 4) {
            throw new IllegalArgumentException("password must be over than 4 characters!");
        }
        if(!pass.matches("^[a-zA-Z]{5,}$")) {
            throw new IllegalArgumentException("password must be english!");
        }
        if(displayname.isEmpty()) {
            throw new IllegalArgumentException("DisplayName cant be empty");
        }

        Account account = new Account(user, pass, displayName);
        accounts.add(account);
        return account;
    }

    public Account login(String username, String password) {
        Account acc = findByUsername(triming(username));
        if(acc == null || password == null || !acc.getPassword().equals(password)) {
            throw new IllegalArgumentException("invalid username or password. try again!");
        }
        return acc;
    }

    private Account findByUsername(String username) {
        if(username == null) {
            return null;
        }
        for(int i=0; i<accounts.size(); i++) {
            Account acc = accounts.get(i);
            if(acc.getUsername().equals(username)) {
                return acc;
            }
        }
        return null;
    }

    private String triming(String txt) {
        if(txt == null) {
            return "";
        }
        return txt.trim();
    }

    public DynamicArray<Account> getAccounts() {
        return accounts;
    }
}
