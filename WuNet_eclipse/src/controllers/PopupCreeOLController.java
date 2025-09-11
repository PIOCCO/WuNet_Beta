package controllers;

import java.io.IOException;

import Database.OLDAO;
import models.OL;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.scene.Node;


public class PopupCreeOLController {

    @FXML private TextField olNumberField;
    @FXML private TextField articleField; // optional, for future use
    @FXML private TextField qteField;     // optional, for future use
    @FXML private TextField clientField;
    @FXML private TextField dateField;
    @FXML private TextField etatField;
    @FXML private Button btnCancel;
    
    private CreationOLController mainController;

    // Setter to pass main controller
    public void setMainController(CreationOLController controller) {
        this.mainController = controller;
    }
    
    @FXML
    private void onCancel() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Views/DashBoard.fxml"));
            Parent dashboardRoot = loader.load();

            // Get current stage
            Stage stage = (Stage) btnCancel.getScene().getWindow();

            // Set new scene
            Scene scene = new Scene(dashboardRoot);
            stage.setScene(scene);
            stage.setTitle("Dashboard");
            stage.sizeToScene(); // optional: adjust stage size to FXML
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
            // Optionally show an alert dialog here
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
    
    @FXML
    private void handleCancel(ActionEvent event) {
        // Example: close the popup window
        ((Stage) ((Node) event.getSource()).getScene().getWindow()).close();
    }

}
