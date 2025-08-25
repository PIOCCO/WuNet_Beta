package controllers;

import Database.OLDAO;
import models.OL;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class PopupCreeOLController {

    @FXML private TextField olNumberField;
    @FXML private TextField articleField; // optional, for future use
    @FXML private TextField qteField;     // optional, for future use
    @FXML private TextField clientField;
    @FXML private TextField dateField;
    @FXML private TextField etatField;

    private CreationOLController mainController;

    // Setter to pass main controller
    public void setMainController(CreationOLController controller) {
        this.mainController = controller;
    }

    @FXML
    public void handleCancel() {
        Stage stage = (Stage) olNumberField.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void handleAdd() {
        String numeroOL = olNumberField.getText();
        String client = clientField.getText();
        String dateCommande = dateField.getText();
        String etat = etatField.getText();

        if (numeroOL.isEmpty() || client.isEmpty()) {
            // You can show an alert here if needed
            return;
        }

        OL newOl = new OL(numeroOL, client, dateCommande, etat);
        OLDAO.saveOL(newOl);

        // Refresh main table immediately
        if (mainController != null) {
            mainController.loadOLTable(); // Must be public
        }

        Stage stage = (Stage) olNumberField.getScene().getWindow();
        stage.close();
    }
}
