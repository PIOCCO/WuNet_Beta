package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.control.Alert.AlertType;
import models.Article;

import java.io.IOException;
import java.sql.*;

public class CreateArticlePopupController {
	
	@FXML private Button btnCancel;
    @FXML private TextField designationSuccincteField;
    @FXML private TextField nomenclatureField;
    @FXML private TextField uniteDistributionField;

    private final String DB_URL = "jdbc:sqlite:Wunet.db";
    private Article createdArticle;

    public Article getCreatedArticle() {
        return createdArticle;
    }

    @FXML
    private void onCreateArticle() {
        String designation = designationSuccincteField.getText();
        String nomenclature = nomenclatureField.getText();
        String unite = uniteDistributionField.getText();

        if (designation.isEmpty() || nomenclature.isEmpty() || unite.isEmpty()) {
            Alert alert = new Alert(AlertType.WARNING, "Please fill in all fields.");
            alert.showAndWait();
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO articles(designationSuccincte, nomenclature, uniteDistribution) VALUES (?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, designation);
            pstmt.setString(2, nomenclature);
            pstmt.setString(3, unite);
            pstmt.executeUpdate();

            // Get generated ID
            ResultSet keys = pstmt.getGeneratedKeys();
            int generatedId = 0;
            if (keys.next()) {
                generatedId = keys.getInt(1);
            }

            // Save the created article to return to parent
            createdArticle = new Article(generatedId, designation, nomenclature, unite);

            // Close the popup
            ((Stage) designationSuccincteField.getScene().getWindow()).close();

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(AlertType.ERROR, "Failed to create article.");
            alert.showAndWait();
        }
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
            // Optionally show an alert dialog here
        }
    }

}
