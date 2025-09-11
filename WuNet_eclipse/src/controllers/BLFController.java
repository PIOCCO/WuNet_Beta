package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Node;
import models.BLF;
import models.Article;
import Database.ArticleDAO;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

public class BLFController {

    @FXML private TextField txtNBLF;
    @FXML private TextField txtDateBLF;
    @FXML private TextField txtRemiseCT;
    @FXML private ComboBox<String> comboReception;
    @FXML private ComboBox<String> comboCommande;
    @FXML private TextField txtNOL;
    @FXML private TableView<BLF> table;
    @FXML private TableColumn<BLF, String> colNumero;
    @FXML private TableColumn<BLF, String> colDate;
    @FXML private TableColumn<BLF, String> colRemise;
    @FXML private TableColumn<BLF, String> colReception;
    @FXML private TableColumn<BLF, String> colCommande;
    @FXML private TableColumn<BLF, String> colOL;

    private ObservableList<BLF> blfList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Fill combo boxes
        comboReception.getItems().addAll("Reception 1", "Reception 2");
        comboCommande.getItems().addAll("Commande 1", "Commande 2");

        // Set up table columns
        colNumero.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getNumeroBLF()));
        colDate.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDateBLF()));
        colRemise.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRemiseCT()));
        colReception.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getNumeroReception()));
        colCommande.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCommande()));
        colOL.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getNumeroOL()));

        table.setItems(blfList);

        // Show selected BLF in form fields
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) showBLF();
        });
    }

    @FXML
    private void createBLF() {
        BLF blf = new BLF(
                txtNBLF.getText(),
                txtDateBLF.getText(),
                txtRemiseCT.getText(),
                comboReception.getValue(),
                comboCommande.getValue(),
                txtNOL.getText()
        );
        blfList.add(blf);
        clearFields();
    }

    @FXML
    private void modifyBLF() {
        BLF selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) {
            selected.setNumeroBLF(txtNBLF.getText());
            selected.setDateBLF(txtDateBLF.getText());
            selected.setRemiseCT(txtRemiseCT.getText());
            selected.setNumeroReception(comboReception.getValue());
            selected.setCommande(comboCommande.getValue());
            selected.setNumeroOL(txtNOL.getText());
            table.refresh();
            clearFields();
        }
    }

    @FXML
    public void selectArticle(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Views/SelectArticlePopup.fxml"));
            Parent root = loader.load();

            ArticleSelectPopupController popupController = loader.getController();

            // Load articles from SQLite using ArticleDAO
            ObservableList<Article> articles = FXCollections.observableArrayList(ArticleDAO.getAllArticles());
            popupController.setArticles(articles);

            Stage popupStage = new Stage();
            popupStage.setTitle("Select Article");
            popupStage.initModality(Modality.WINDOW_MODAL);
            popupStage.initOwner(((Node) event.getSource()).getScene().getWindow());
            popupStage.setScene(new Scene(root));
            popupStage.showAndWait();

            Article selectedArticle = popupController.getSelectedArticle();
            if (selectedArticle != null) {
                txtNOL.setText(selectedArticle.getNomenclature()); // or whatever column you want
                System.out.println("Selected article: " + selectedArticle.getNomenclature());
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void deleteBLF() {
        BLF selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) {
            blfList.remove(selected);
            clearFields();
        }
    }

    @FXML
    private void handleQuit() {
        System.exit(0);
    }

    private void clearFields() {
        txtNBLF.clear();
        txtDateBLF.clear();
        txtRemiseCT.clear();
        txtNOL.clear();
        comboReception.setValue(null);
        comboCommande.setValue(null);
    }

    @FXML
    public void showBLF() {
        BLF selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) {
            txtNBLF.setText(selected.getNumeroBLF());
            txtDateBLF.setText(selected.getDateBLF());
            txtRemiseCT.setText(selected.getRemiseCT());
            comboReception.setValue(selected.getNumeroReception());
            comboCommande.setValue(selected.getCommande());
            txtNOL.setText(selected.getNumeroOL());
        }
    }

    // Dummy method, replace with your actual article source
    private List<Article> getArticles() {
        return new ArrayList<>();
    }
}
