package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;


import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;

public class UtilisateurController {
    @FXML private StackPane mainPane;

    @FXML
    public void goToCommandes() {
        loadView("/views/CommandeView.fxml");
    }

    @FXML
    public void goToReceptions() {
        loadView("/Views/ReceptionView.fxml");
    }

    @FXML
    public void goToUtilisateurs() {
        System.out.println("Going to Utilisateurs...");
        loadView("/Views/UtilisateurView.fxml");
    }

    @FXML
    public void goToCreeCommande() {
        loadView("/Views/CreeCommandeView.fxml");
    }

    @FXML
    public void goToHomePage() {
        loadView("/Views/HomePage.fxml");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        System.out.println("Logout clicked");
        // You can add logic to return to login screen if needed
    }

    @FXML
    private void handleQuit(ActionEvent event) {
        Platform.exit(); // This exits the application
    }

    @FXML
    private void showAbout(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("À propos");
        alert.setHeaderText("Application de Gestion");
        alert.setContentText("Développée avec JavaFX.\nVersion 1.0");
        alert.showAndWait();
    }

    @FXML
    private void openDocumentation(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Documentation");
        alert.setHeaderText("Guide utilisateur");
        alert.setContentText("Documentation non disponible pour le moment.");
        alert.showAndWait();
    }

    @FXML
    public void goToBLF() {
        Object controller = loadView("/views/BLFView.fxml");
        if (controller instanceof BLFController) {
            BLFController blfController = (BLFController) controller;
            blfController.showBLF();  // call your method here
        }
    }

    @FXML
    private Label sessionLabel;

    public void setUsername(String username) {
        System.out.println("setUsername called with " + username);
        sessionLabel.setText("Session de " + username);
    }


    private Object loadView(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Pane pane = loader.load();
            mainPane.getChildren().setAll(pane);
            return loader.getController();  // Return controller instance
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }// Corrected loadView method to return the controller instance

}
