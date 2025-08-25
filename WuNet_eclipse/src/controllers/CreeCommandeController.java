package controllers;

import models.Commande;
import models.CommandeData;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;

import Database.CommandeDAO; // Note: match your package name for SQLite DAO
import java.io.IOException;
import java.sql.SQLException;

public class CreeCommandeController {

    // Controls from CreeCommande.fxml (commande form)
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

    // Controls from CreationOL.fxml (order lines)
    @FXML private TableView<?> olTable;

    @FXML
    private void initialize() {
        if (CommandeData.currentCommande != null) {
            restoreCommandeData();
        }
    }

    private boolean saveCommandeData() {
        StringBuilder errors = new StringBuilder();

        // Validate required fields
        if (idField == null || idField.getText().isEmpty()) {
            errors.append("ID est requis.\n");
        }
        if (fournisseurField == null || fournisseurField.getText().isEmpty()) {
            errors.append("Fournisseur est requis.\n");
        }
        if (montantField == null || montantField.getText().isEmpty()) {
            errors.append("Montant est requis.\n");
        }

        // Validate numeric value
        double montant = 0;
        if (montantField != null && !montantField.getText().isEmpty()) {
            try {
                montant = Double.parseDouble(montantField.getText());
            } catch (NumberFormatException e) {
                errors.append("Montant invalide. Veuillez entrer un nombre valide.\n");
            }
        }

        // Optional: validate other fields if needed
        if (statutField != null && statutField.getText().isEmpty()) {
            errors.append("Statut est requis.\n");
        }
        if (typeField != null && typeField.getText().isEmpty()) {
            errors.append("Type est requis.\n");
        }
        if (designationField != null && designationField.getText().isEmpty()) {
            errors.append("Désignation est requise.\n");
        }

        // If there are any errors, show them all at once
        if (errors.length() > 0) {
            showError(errors.toString());
            return false;
        }

        // If no errors, save the Commande
        String id = idField.getText();
        String fournisseur = fournisseurField.getText();
        String statut = statutField.getText();
        String type = typeField.getText();
        String designation = designationField.getText();
        String uniteAchat = uniteAchatField.getText();
        String direction = directionField.getText();
        String delaiPar = delaiParField.getText();
        String observation = observationField.getText();

        CommandeData.currentCommande = new Commande(id, fournisseur, montant, statut,
                type, designation, uniteAchat, direction, delaiPar, observation);

        return true;
    }

    private void restoreCommandeData() {
        Commande cmd = CommandeData.currentCommande;
        if (cmd == null) return;

        idField.setText(cmd.getId());
        fournisseurField.setText(cmd.getFournisseur());
        montantField.setText(String.valueOf(cmd.getMontant()));
        statutField.setText(cmd.getStatut());
        typeField.setText(cmd.getType());
        designationField.setText(cmd.getDesignation());
        uniteAchatField.setText(cmd.getUniteAchat());
        directionField.setText(cmd.getDirection());
        delaiParField.setText(cmd.getDelaiPar());
        observationField.setText(cmd.getObservation());
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void handleNextToOL(ActionEvent event) {
        if (saveCommandeData()) {
            try {
                CommandeDAO.save(CommandeData.currentCommande);
            } catch (SQLException e) {
                showError("Erreur SQLite : " + e.getMessage());
                return;
            }
            loadScene(event, "/Views/CreationOL.fxml");
        }
    }

    @FXML
    public void BackToDashBoard(ActionEvent event) {
        loadScene(event, "/Views/DashBoard.fxml");
    }

    @FXML
    public void handleRetourToCommande(ActionEvent event) {
        loadScene(event, "/Views/CreeCommande.fxml");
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
            showError("Erreur lors du chargement de la scène: " + e.getMessage());
        }
    }
}
