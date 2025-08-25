package controllers;

import Database.CommandeDAO;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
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

    private Commande currentCommande;

    // Populate the fields with the selected Commande
    public void setCommandeData(Commande commande) {
        this.currentCommande = commande;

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
    }

    // Update the Commande in DB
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
                // Close the window
                Stage stage = (Stage) idField.getScene().getWindow();
                stage.close();
            } catch (Exception e) {
                e.printStackTrace();
                // You can show an alert here
            }
        }
    }

    @FXML
    public void handleCancel() {
        Stage stage = (Stage) idField.getScene().getWindow();
        stage.close();
    }
}
