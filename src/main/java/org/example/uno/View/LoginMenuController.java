package org.example.uno.View;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.uno.Controller.AccountManager;
import org.example.uno.Controller.CurrentAccount;
import org.example.uno.Main;
import org.example.uno.Model.entity.Account;

import java.io.IOException;

import static org.example.uno.Controller.CurrentAccount.login;

public class LoginMenuController {

    @FXML
    private TextField displayName;

    @FXML
    private Label errorLabel;

    @FXML
    private PasswordField loginPassword;

    @FXML
    private TextField loginUsername;

    @FXML
    private PasswordField registerPassword;

    @FXML
    private TextField registerUsername;

    @FXML
    void handleBack(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("mainMenu.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Main.setScene(scene);
    }

    AccountManager accountManager = AccountManager.getInstance();
    @FXML
    void handleLogin(ActionEvent event) {
        String username = loginUsername.getText();
        String password = loginPassword.getText();

        try {
            Account account = accountManager.login(username, password);
            CurrentAccount.login(account);

            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("GameSetup.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Main.setScene(scene);
        } catch (IllegalArgumentException ex) {
            errorLabel.setVisible(true);
            errorLabel.setText(ex.getMessage());

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void handleRegister(ActionEvent event) {
        String username = registerUsername.getText();
        String password = registerPassword.getText();
        String displayname = displayName.getText();

        try {
            Account account = accountManager.register(username, password,displayname);
            CurrentAccount.login(account);

            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("GameSetup.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Main.setScene(scene);
        } catch (IllegalArgumentException ex) {
            errorLabel.setVisible(true);
            errorLabel.setText(ex.getMessage());

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
    }
}
