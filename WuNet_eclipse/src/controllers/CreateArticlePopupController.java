package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.control.Alert.AlertType;
import models.Article;
import models.CommandeArticle;

import java.io.IOException;
import java.sql.*;

public class CreateArticlePopupController {

    @FXML private Button btnCancel;
    @FXML private TextField designationSuccincteField;
    @FXML private TextField nomenclatureField;
    @FXML private TextField uniteDistributionField;

    private final String DB_URL = "jdbc:sqlite:Wunet.db";

    // Objects to return to parent
    private Article createdArticle;
    private CommandeArticle createdCommandeArticle;

    // We need the commandeId from parent controller
    private int commandeId;

    public void setCommandeId(int commandeId) {
        this.commandeId = commandeId;
    }

    public Article getCreatedArticle() {
        return createdArticle;
    }

    public CommandeArticle getCreatedCommandeArticle() {
        return createdCommandeArticle;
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

        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            conn.setAutoCommit(false);

            // Insert into articles
            String insertArticleSQL =
                "INSERT INTO articles(designationSuccincte, nomenclature, uniteDistribution) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertArticleSQL, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, designation);
                pstmt.setString(2, nomenclature);
                pstmt.setString(3, unite);
                pstmt.executeUpdate();

                ResultSet keys = pstmt.getGeneratedKeys();
                int articleId = keys.next() ? keys.getInt(1) : 0;

                createdArticle = new Article(articleId, designation, nomenclature, unite);

                // Link article with commande
                String insertRelationSQL =
                    "INSERT INTO commandes_articles(commande_id, article_id, quantity) VALUES (?, ?, ?)";
                try (PreparedStatement pstmt2 = conn.prepareStatement(insertRelationSQL, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt2.setInt(1, commandeId);
                    pstmt2.setInt(2, articleId);
                    pstmt2.setInt(3, 1); // default quantity
                    pstmt2.executeUpdate();

                    ResultSet keys2 = pstmt2.getGeneratedKeys();
                    int relationId = keys2.next() ? keys2.getInt(1) : 0;

                    createdCommandeArticle = new CommandeArticle(relationId, commandeId, articleId, 1);
                }

                conn.commit();

                // Close popup
                ((Stage) designationSuccincteField.getScene().getWindow()).close();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(AlertType.ERROR, "Failed to create article with commande.");
            alert.showAndWait();
        }
    }

    @FXML
    private void onCancel() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Views/DashBoard.fxml"));
            Parent dashboardRoot = loader.load();

            Stage stage = (Stage) btnCancel.getScene().getWindow();
            Scene scene = new Scene(dashboardRoot);
            stage.setScene(scene);
            stage.setTitle("Dashboard");
            stage.sizeToScene();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
