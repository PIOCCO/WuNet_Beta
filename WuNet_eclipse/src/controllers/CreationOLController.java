package controllers;

import Database.OLDAO;
import models.OL;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.scene.Node;


import java.io.IOException;
import java.util.List;

public class CreationOLController {

    @FXML
    private TableView<OL> olTable;

    @FXML
    private TableColumn<OL, String> numeroOLColumn;
    @FXML
    private TableColumn<OL, String> clientColumn;
    @FXML
    private TableColumn<OL, String> dateCommandeColumn;
    @FXML
    private TableColumn<OL, String> etatColumn;

    @FXML
    public void initialize() {
        // Initialize SQLite DB
        OLDAO.initDatabase();

        // Setup table columns
        numeroOLColumn.setCellValueFactory(new PropertyValueFactory<>("numeroOL"));
        clientColumn.setCellValueFactory(new PropertyValueFactory<>("client"));
        dateCommandeColumn.setCellValueFactory(new PropertyValueFactory<>("dateCommande"));
        etatColumn.setCellValueFactory(new PropertyValueFactory<>("etat"));

        // Load data into table
        loadOLTable();
    }

    @FXML
    public void handleRetourToCommande(ActionEvent event) {
        loadScene(event, "/Views/CreeCommandeView.fxml");
    }

    @FXML
    public void handleNextToArticle(ActionEvent event) {
        loadScene(event, "/Views/CreationArticle.fxml");
    }

    @FXML
    public void BackToDashBoard(ActionEvent event) {
        loadScene(event, "/Views/DashBoard.fxml");
    }

    @FXML
    public void CreateNewOl(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Views/PopupCreeOL.fxml"));
            Parent root = loader.load();

            // Pass this controller to popup
            PopupCreeOLController popupController = loader.getController();
            popupController.setMainController(this);

            Stage popupStage = new Stage();
            popupStage.setTitle("Créer un Nouvel OL");
            popupStage.initOwner(((Node) event.getSource()).getScene().getWindow());
            popupStage.setScene(new Scene(root));
            popupStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Make loadOLTable public
    public void loadOLTable() {
        List<OL> olList = OLDAO.getAllOLs();
        olTable.getItems().setAll(olList);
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
        }
    }
}
