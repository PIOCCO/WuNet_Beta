package controllers;

import Database.ArticleDAO;
import models.Article;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.util.List;

public class CreationArticleController {

    @FXML private TextField designationSuccincteField;
    @FXML private TextField nomenclatureField;
    @FXML private TextField uniteDistributionField;

    @FXML private TableView<Article> articleTable;
    @FXML private TableColumn<Article, Integer> colId;
    @FXML private TableColumn<Article, String> colDesignationSuccincte;
    @FXML private TableColumn<Article, String> colNomenclature;
    @FXML private TableColumn<Article, String> colUniteDistribution;

    private ObservableList<Article> articles = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Setup table columns
        colId.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleIntegerProperty(data.getValue().getId()).asObject());
        colDesignationSuccincte.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getDesignationSuccincte()));
        colNomenclature.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getNomenclature()));
        colUniteDistribution.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getUniteDistribution()));

        articleTable.setItems(articles);

        // Load existing articles from DB
        loadArticlesFromDB();
    }

    private void loadArticlesFromDB() {
        try {
            List<Article> dbArticles = ArticleDAO.getAllArticles();
            articles.clear();
            articles.addAll(dbArticles);
        } catch (Exception e) {
            showError("Erreur lors du chargement des articles : " + e.getMessage());
        }
    }

    @FXML
    public void openSelectArticlePopup(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Views/CreateArticlePopup.fxml"));
            Parent root = loader.load();

            CreateArticlePopupController popupController = loader.getController();

            Stage stage = new Stage();
            stage.setTitle("Créer un Article");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            // Get the created article after popup closes
            Article created = popupController.getCreatedArticle();
            if (created != null) {
                boolean saved = ArticleDAO.saveArticle(created);
                if (saved) {
                    articles.add(created);
                } else {
                    showError("Impossible de sauvegarder l'article en base de données.");
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            showError("Erreur lors de l'ouverture du popup : " + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void handleFinish(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    public void BackToDashBoard(ActionEvent event) {
        loadScene(event, "/Views/DashBoard.fxml");
    }

    @FXML
    public void handleRetourToOL(ActionEvent event) {
        loadScene(event, "/Views/CreationOL.fxml");
    }

    private void loadScene(ActionEvent event, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Erreur lors du chargement de la scène : " + e.getMessage());
        }
    }
}
