    package controllers;

    import javafx.fxml.FXML;
    import javafx.scene.control.*;
    import models.Utilisateur;
    import javafx.fxml.FXMLLoader;
    import javafx.scene.Parent;
    import javafx.scene.Scene;
    import javafx.stage.Stage;
    import javafx.scene.Node;
    import javafx.event.ActionEvent;

    import java.util.ArrayList;
    import java.util.List;

    public class AuthentificationController {

        @FXML
        private TextField usernameField;
        @FXML
        private PasswordField passwordField;
        @FXML
        private Label errorLabel;

        private List<Utilisateur> users = new ArrayList<>();


        private <T> void loadScene(ActionEvent event, String fxmlPath, String username, Class<T> controllerClass) throws Exception {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            T controller = loader.getController();

            if (controller instanceof DepartementController) {
                ((DepartementController) controller).setUsername(username);
            } else if (controller instanceof AgentController) {
                ((AgentController) controller).setUsername(username);
            } else if (controller instanceof TechnicienController) {
                ((TechnicienController) controller).setUsername(username);
            }
            // NO setUsername call for DepartementController or others!

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        }



        public void initialize() {
            // Sample users
            users.add(new Utilisateur("Ahmed", "0000", "Admin"));
            users.add(new Utilisateur("01", "1111", "Agent"));
            users.add(new Utilisateur("01", "1212", "Technicien"));
        }

        @FXML
        private void handleLoginAction(ActionEvent event) {
            String enteredUsername = usernameField.getText();
            String enteredPassword = passwordField.getText();

            for (Utilisateur user : users) {
                if (user.getUsername().equals(enteredUsername) &&
                        user.getPassword().equals(enteredPassword)) {

                    String role = user.getRole();

                    try {
                        switch (role) {
                            case "Admin":
                                loadScene(event, "/Views/AllDepartement.fxml", user.getUsername(), DepartementController.class);
                                break;
                            case "Agent":
                                loadScene(event, "/Views/AgentPage.fxml", user.getUsername(), AgentController.class);
                                break;
                            case "Technicien":
                                loadScene(event, "/Views/TechnicienPanel.fxml", user.getUsername(), TechnicienController.class);
                                break;
                            default:
                                errorLabel.setText("Unknown role");
                                errorLabel.setVisible(true);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        errorLabel.setText("Navigation error: " + e.getMessage());
                        errorLabel.setVisible(true);
                    }

                    return;
                }
            }

            // If login failed
            errorLabel.setText("Invalid username or password");
            errorLabel.setVisible(true);
        }
    }
