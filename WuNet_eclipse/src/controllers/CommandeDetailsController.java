package controllers;

import java.io.IOException;

import Database.CommandeDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import models.Article;
import models.OL;
import models.Commande;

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
    @FXML private Button btnCancel;
    
    @FXML private TableView<Article> articlesTable;
    @FXML private TableColumn<Article, String> articleIdColumn;
    @FXML private TableColumn<Article, String> articleDesignationColumn;
    @FXML private TableColumn<Article, String> articleUniteColumn;

    @FXML private TableView<OL> olsTable;
    @FXML private TableColumn<OL, String> olIdColumn;
    @FXML private TableColumn<OL, String> olDescriptionColumn;

    private Commande currentCommande;

    	
    // --- Fill fields and tables ---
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

     // Article table columns
        articleIdColumn.setCellValueFactory(data ->
            new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        articleDesignationColumn.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getDesignationSuccincte()));
        articleUniteColumn.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getUniteDistribution()));

        // OL table columns
        olIdColumn.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getNumeroOL()));
        olDescriptionColumn.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getClient()));

        // Populate tables
        if (commande.getArticles() != null) {
            articlesTable.getItems().setAll(commande.getArticles());
        }
        if (commande.getOls() != null) {
            olsTable.getItems().setAll(commande.getOls());
        }
    }

    // --- Save changes ---
    @FXML
    public void handleSave() {
        if (currentCommande != null) {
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

            try {
                CommandeDAO.save(currentCommande); // save updates to DB
                Stage stage = (Stage) idField.getScene().getWindow();
                stage.close();
            } catch (Exception e) {
                e.printStackTrace();
                // TODO: show alert dialog
            }
        }
    }

    // --- Cancel ---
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
