package org.example.uno.View;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import org.example.uno.Controller.TurnManager;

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
    void submit(ActionEvent event) {
        if(playerCounter < c) {
            String name = namebar.getText().trim();
            if(name.isEmpty()) {
                errorLabel.setVisible(true);
                errorLabel.setText("Player Name cant be empty!");
            } else {

                errorLabel.setVisible(false);
                playerCounter++;
                counter.setText(Integer.toString(playerCounter));
                namebar.clear();
                //اینحا باید اسم پلیر هارو تنظیم کنیم توی یه ارایه ای چیزی که هستن
            }

        } else {
            //صفحه بعدی لود شه
        }
    }

    private int playerCounter = 1;
    private int c;
    TurnManager tm = TurnManager.getInstance();

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        c = tm.getRealPlayers() - 1;
        counter.setText(Integer.toString(playerCounter));
    }
}