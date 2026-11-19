package org.example.uno.View;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import org.example.uno.Controller.TurnManager;
import org.example.uno.Main;

import java.io.IOException;

public class EnterNamesController {

    @FXML
    private Text counter;

    @FXML
    private TextField namebar;

    @FXML
    private Label errorLabel;

    @FXML
    void back(ActionEvent event) {

    }

    @FXML
    void submit(ActionEvent event) throws IOException {
        String name = namebar.getText().trim();
        if(name.isEmpty()) {
            errorLabel.setVisible(true);
            errorLabel.setText("Player name cant be empty!");
            return;
        }

        tm.addRealPlayerName(name);
        enteredCount++;
        namebar.clear();
        errorLabel.setVisible(false);
        if(enteredCount == required) {
            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("EndGameMode.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Main.setScene(scene);
        } else {
            counter.setText(Integer.toString(enteredCount + 1));
        }
    }

    private int enteredCount = 0;
    private int required;
    private final TurnManager tm = TurnManager.getInstance();

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        required = tm.getRealPlayers() - 1;
        counter.setText(Integer.toString(enteredCount + 1));
    }
}