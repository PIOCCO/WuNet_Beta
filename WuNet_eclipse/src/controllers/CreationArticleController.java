package controllers;

import Database.ArticleDAO;
import Database.CommandeArticleDAO; // You should have a DAO for commandes_articles
import models.Article;
import models.CommandeArticle;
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
    @FXML private TextField quantityField;

    @FXML private TableView<Article> articleTable;
    @FXML private TableColumn<Article, Integer> colId;
    @FXML private TableColumn<Article, String> colDesignationSuccincte;
    @FXML private TableColumn<Article, String> colNomenclature;
    @FXML private TableColumn<Article, String> colUniteDistribution;

    private ObservableList<Article> articles = FXCollections.observableArrayList();

    // For linking to a specific commande
    private int commandeId;

    public void setCommandeId(int commandeId) {
        this.commandeId = commandeId;
    }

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

    @FXML
    public void onSelectArticle(ActionEvent event) {
        Article selected = articleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Veuillez sélectionner un article.");
            return;
        }

        int quantity = 1;
        try {
            quantity = Integer.parseInt(quantityField.getText());
        } catch (NumberFormatException e) {
            // default stays 1
        }

        try {
            CommandeArticle ca = new CommandeArticle(0, commandeId, selected.getId(), quantity);
            boolean saved = CommandeArticleDAO.addArticleToCommande(ca);
            if (saved) {
                new Alert(Alert.AlertType.INFORMATION, 
                    "Article ajouté à la commande avec succès !").showAndWait();
            } else {
                showError("Impossible d'ajouter l'article à la commande.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur lors de l'ajout de l'article à la commande : " + e.getMessage());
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
