package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import models.Utilisateur;
import utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class AuthentificationController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private List<Utilisateur> users = new ArrayList<>();

    public void initialize() {
        // Sample users
        users.add(new Utilisateur("Ahmed", "0000", "Admin"));
        users.add(new Utilisateur("01", "1111", "Agent"));
        users.add(new Utilisateur("02", "1212", "Technicien"));
    }

    @FXML
    private void handleLoginAction() {
        String enteredUsername = usernameField.getText();
        String enteredPassword = passwordField.getText();

        for (Utilisateur user : users) {
            if (user.getUsername().equals(enteredUsername) &&
                    user.getPassword().equals(enteredPassword)) {

                // Add user to session
                SessionManager.addUser(user);

                // Open new dashboard window
                openDashboard(user);

                // Clear login fields
                usernameField.clear();
                passwordField.clear();
                errorLabel.setVisible(false);

                return;
            }
        }

        errorLabel.setText("Invalid username or password");
        errorLabel.setVisible(true);
    }

    private void openDashboard(Utilisateur user) {
        try {
            String fxmlPath = switch (user.getRole()) {
                case "Admin" -> "/Views/AllDepartement.fxml";
                case "Agent" -> "/Views/AgentPage.fxml";
                case "Technicien" -> "/Views/TechnicienPanel.fxml";
                default -> null;
            };

            if (fxmlPath == null) return;

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            // Pass username to the controller
            Object controller = loader.getController();
            if (controller instanceof DepartementController dc) dc.setUsername(user.getUsername());
            else if (controller instanceof AgentController ac) ac.setUsername(user.getUsername());
            else if (controller instanceof TechnicienController tc) tc.setUsername(user.getUsername());

            Stage stage = new Stage();
            stage.setTitle(user.getUsername() + " - Dashboard");
            stage.setScene(new Scene(root));
         // Optional: set preferred size instead of maximizing
            stage.setWidth(800);
            stage.setHeight(600);

            // Ensure the user can close the window
            stage.setResizable(true);  
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
