package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.scene.control.Alert.AlertType;
import models.Article;
import Database.ArticleDAO;
import javafx.scene.Parent;
import java.io.IOException;

import java.sql.*;

public class ArticleSelectPopupController {

    @FXML private TableView<Article> articleTable;
    @FXML private TableColumn<Article, Integer> colId;
    @FXML private TableColumn<Article, String> colDesignationSuccincte;
    @FXML private TableColumn<Article, String> colNomenclature;
    @FXML private TableColumn<Article, String> colUniteDistribution;

    @FXML private Button btnSelect;
    @FXML private Button btnCancel;

    // Input fields for new article
    @FXML private TextField designationSuccincteField;
    @FXML private TextField nomenclatureField;
    @FXML private TextField uniteDistributionField;

    private Article selectedArticle;

    @FXML
    public void initialize() {
        // Set up table columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDesignationSuccincte.setCellValueFactory(new PropertyValueFactory<>("designationSuccincte"));
        colNomenclature.setCellValueFactory(new PropertyValueFactory<>("nomenclature"));
        colUniteDistribution.setCellValueFactory(new PropertyValueFactory<>("uniteDistribution"));

        // Load data from database
        articleTable.setItems(loadArticlesFromDatabase());
    }

    private ObservableList<Article> loadArticlesFromDatabase() {
        ObservableList<Article> articles = FXCollections.observableArrayList();
        articles.addAll(ArticleDAO.getAllArticles());
        return articles;
    }

    // Add a new article to DB and TableView
    @FXML
    private void onAddArticle() {
        String designation = designationSuccincteField.getText().trim();
        String nomenclature = nomenclatureField.getText().trim();
        String unite = uniteDistributionField.getText().trim();

        if (designation.isEmpty() || nomenclature.isEmpty() || unite.isEmpty()) {
            Alert alert = new Alert(AlertType.WARNING, "All fields must be filled.");
            alert.showAndWait();
            return;
        }

        Article newArticle = new Article(0, designation, nomenclature, unite);

        // Save to DB
        boolean saved = ArticleDAO.saveArticle(newArticle);
        if (saved) {
            // Add to TableView
            articleTable.getItems().add(newArticle);

            // Clear input fields
            designationSuccincteField.clear();
            nomenclatureField.clear();
            uniteDistributionField.clear();
        } else {
            Alert alert = new Alert(AlertType.ERROR, "Failed to save article.");
            alert.showAndWait();
        }
    }

    @FXML
    private void onOpenCreateArticlePopup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Views/CreateArticlePopup.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Créer un Article");
            stage.showAndWait();

            // Get the created article from popup
            CreateArticlePopupController controller = loader.getController();
            Article newArticle = controller.getCreatedArticle();

            if (newArticle != null) {
                // Only add to TableView, DO NOT save again to DB
                articleTable.getItems().add(newArticle);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to open Create Article popup.");
            alert.showAndWait();
        }
    }

    @FXML
    private void onSelect() {
        selectedArticle = articleTable.getSelectionModel().getSelectedItem();
        if (selectedArticle != null) {
            ((Stage) btnSelect.getScene().getWindow()).close();
        } else {
            Alert alert = new Alert(AlertType.WARNING, "Please select an article.");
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

    public Article getSelectedArticle() {
        return selectedArticle;
    }

    public void setArticles(ObservableList<Article> articles) {
        articleTable.setItems(articles);
    }
}
