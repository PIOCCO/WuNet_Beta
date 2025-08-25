package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class TechnicienController {

    @FXML
    private Label sessionLabel;

    public void setUsername(String username) {
        sessionLabel.setText("Session de " + username);
    }
}
