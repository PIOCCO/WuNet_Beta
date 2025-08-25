package controllers;


import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;

public class DepartementController {

    private String username;  // store username here

    @FXML
    private void goToResources(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Views/DashBoard.fxml"));
            Parent root = loader.load();

            UtilisateurController dashboardController = loader.getController();
            dashboardController.setUsername(username);  // pass username here!

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToTransit(ActionEvent event) throws IOException {
        loadPage(event, "/Views/DashBoard.fxml");
    }


    @FXML
    private Label sessionLabel;

    public void setUsername(String username) {
        System.out.println("setUsername called with " + username);
        this.username = username;
        if (sessionLabel != null && username != null) {
            sessionLabel.setText("Session de " + username);
        }
    }

    private void loadPage(ActionEvent event, String fxmlPath) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();
    }
}
