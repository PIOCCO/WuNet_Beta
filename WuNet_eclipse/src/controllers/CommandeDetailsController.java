package controllers;

import Database.CommandeDAO;
import Database.CommandeArticleDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import models.Article;
import models.OL;
import models.Commande;

import java.util.List;

public class CommandeDetailsController {

    @FXML private TextField idField;
    @FXML private TextField fournisseurField;
    @FXML private TextField montantField;
    @FXML private TextField statutField;
    @FXML private TextField typeField;
    @FXML private TextField designationField;
    @FXML private TextField uniteAchatField;
    @FXML private TextField directionField;
    @FXML private TextField delaiParField;
    @FXML private TextField observationField;

    @FXML private TableView<Article> articlesTable;
    @FXML private TableColumn<Article, String> articleIdColumn;
    @FXML private TableColumn<Article, String> articleDesignationColumn;
    @FXML private TableColumn<Article, String> articleUniteColumn;

    @FXML private TableView<OL> olsTable;
    @FXML private TableColumn<OL, String> olIdColumn;
    @FXML private TableColumn<OL, String> olDescriptionColumn;

    private Commande currentCommande;

    // --- Initialize table columns ---
    @FXML
    private void initialize() {
        articleIdColumn.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        articleDesignationColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getDesignationSuccincte()));
        articleUniteColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getUniteDistribution()));

        olIdColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getNumeroOL()));
        olDescriptionColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getClient()));

        // Update fields when an article is selected
        articlesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                designationField.setText(newSel.getDesignationSuccincte());
                uniteAchatField.setText(newSel.getUniteDistribution());
            }
        });
    }

    // --- Set the Commande and populate all fields ---
    public void setCommandeData(Commande commande) {
        this.currentCommande = commande;

        // Fill TextFields
        idField.setText(commande.getId());
        fournisseurField.setText(commande.getFournisseur());
        montantField.setText(String.valueOf(commande.getMontant()));
        statutField.setText(commande.getStatut());
        typeField.setText(commande.getType());
        designationField.setText(commande.getDesignation());
        uniteAchatField.setText(commande.getUniteAchat());
        directionField.setText(commande.getDirection());
        delaiParField.setText(commande.getDelaiPar());
        observationField.setText(commande.getObservation());

        // Load articles from DB
        loadArticlesForCommande(commande.getId());

        // Load OLs (if already in the Commande object)
        if (commande.getOls() != null) {
            olsTable.getItems().setAll(commande.getOls());
        }
    }

    // --- Load articles from database ---
    private void loadArticlesForCommande(String commandeId) {
        try {
            List<Article> articles = CommandeArticleDAO.getArticlesForCommande(commandeId);
            currentCommande.getArticles().clear();
            currentCommande.getArticles().addAll(articles);
            articlesTable.getItems().setAll(articles);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load articles: " + e.getMessage());
        }
    }

    // --- Save changes to Commande ---
    @FXML
    public void handleSave() {
        if (currentCommande != null) {
            try {
                currentCommande.setId(idField.getText());
                currentCommande.setFournisseur(fournisseurField.getText());
                currentCommande.setMontant(Double.parseDouble(montantField.getText()));
                currentCommande.setStatut(statutField.getText());
                currentCommande.setType(typeField.getText());
                currentCommande.setDesignation(designationField.getText());
                currentCommande.setUniteAchat(uniteAchatField.getText());
                currentCommande.setDirection(directionField.getText());
                currentCommande.setDelaiPar(delaiParField.getText());
                currentCommande.setObservation(observationField.getText());

                CommandeDAO.save(currentCommande); // Save updates to DB
                Stage stage = (Stage) idField.getScene().getWindow();
                stage.close();
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Failed to save commande: " + e.getMessage());
            }
        }
    }

    // --- Cancel button ---
    @FXML
    public void handleCancel() {
        Stage stage = (Stage) idField.getScene().getWindow();
        stage.close();
    }

    // --- Utility: show alert ---
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
