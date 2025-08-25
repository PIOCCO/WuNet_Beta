package controllers;

import models.Commande;
import Database.CommandeDAO;  // SQLite DAO
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.input.MouseEvent;

import java.sql.SQLException; // <-- new import for SQLite exception handling
import java.util.List;

public class CommandeController {

    @FXML
    private TableView<Commande> tableView;

    @FXML private TableColumn<Commande, String> idColumn;
    @FXML private TableColumn<Commande, String> fournisseurColumn;
    @FXML private TableColumn<Commande, Double> montantColumn;
    @FXML private TableColumn<Commande, String> statutColumn;
    @FXML private TableColumn<Commande, String> typeColumn;
    @FXML private TableColumn<Commande, String> DesignationColumn;
    @FXML private TableColumn<Commande, String> UniteachatColumn;
    @FXML private TableColumn<Commande, String> DirectionColumn;
    @FXML private TableColumn<Commande, String> DelaiParColumn;
    @FXML private TableColumn<Commande, String> ObservationColumn;

    @FXML
    private javafx.scene.control.TextField searchField;

    private final ObservableList<Commande> commandes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Setup column bindings
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        fournisseurColumn.setCellValueFactory(new PropertyValueFactory<>("fournisseur"));
        montantColumn.setCellValueFactory(new PropertyValueFactory<>("montant"));
        statutColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        DesignationColumn.setCellValueFactory(new PropertyValueFactory<>("designation"));
        UniteachatColumn.setCellValueFactory(new PropertyValueFactory<>("uniteAchat"));
        DirectionColumn.setCellValueFactory(new PropertyValueFactory<>("direction"));
        DelaiParColumn.setCellValueFactory(new PropertyValueFactory<>("delaiPar"));
        ObservationColumn.setCellValueFactory(new PropertyValueFactory<>("observation"));

        // Load commandes from SQLite DB
        try {
            List<Commande> fetchedCommandes = CommandeDAO.getAllCommandes(); // SQLite fetch
            commandes.addAll(fetchedCommandes);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Failed to load commandes from SQLite: " + e.getMessage());
        }

        tableView.setItems(commandes);

        // Double-click row to open details
        tableView.setRowFactory(tv -> {
            TableRow<Commande> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 2) {
                    Commande clickedCommande = row.getItem();
                    openCommandeDetails(clickedCommande, event);
                }
            });
            return row;
        });
    }

    @FXML
    private void onSearch(ActionEvent event) {
        String keyword = searchField.getText().toLowerCase().trim();
        if (keyword.isEmpty()) {
            tableView.setItems(commandes);
            return;
        }
        ObservableList<Commande> filtered = commandes.filtered(cmd ->
                cmd.getId().toLowerCase().contains(keyword) ||
                        cmd.getFournisseur().toLowerCase().contains(keyword)
        );
        tableView.setItems(filtered);
    }

    @FXML
    private void onReset(ActionEvent event) {
        searchField.clear();
        tableView.setItems(commandes);
    }

    @FXML
    private void onNew(ActionEvent event) {
        goToCreecommande(event);
    }

    @FXML
    private void onDelete(ActionEvent event) {
        Commande selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                CommandeDAO.delete(selected.getId()); // SQLite delete
                commandes.remove(selected);
                tableView.refresh();
            } catch (SQLException e) {
                e.printStackTrace();
                System.err.println("Failed to delete commande from SQLite: " + e.getMessage());
            }
        } else {
            System.out.println("No commande selected to delete.");
        }
    }

    @FXML
    private void onRefresh(ActionEvent event) {
        commandes.clear();
        try {
            commandes.addAll(CommandeDAO.getAllCommandes()); // SQLite fetch
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Failed to refresh commandes from SQLite: " + e.getMessage());
        }
        tableView.setItems(commandes);
        tableView.refresh();
    }
    
    @FXML
    public void onEdit(ActionEvent event) {
        try {
            // Get the selected Commande from your TableView (example)
            Commande selectedCommande = tableView.getSelectionModel().getSelectedItem();
            if (selectedCommande == null) {
                System.out.println("Veuillez sélectionner une commande à modifier.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CommandeDetails.fxml"));
            Parent root = loader.load();

            // Get controller and pass selected Commande
            CommandeDetailsController controller = loader.getController();
            controller.setCommandeData(selectedCommande);

            // Create a new stage for editing
            Stage stage = new Stage();
            stage.setTitle("Modifier Commande");
            stage.setScene(new Scene(root));

            // Get current stage from event if parentStage is not set
            Stage parentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            if (parentStage != null) {
                stage.initOwner(parentStage);
            }

            stage.showAndWait(); // modal window

            // Refresh table after closing
            onRefresh(null);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void openCommandeDetails(Commande commande, MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/CommandeDetails.fxml"));
            Parent root = loader.load();

            CommandeDetailsController controller = loader.getController();
            controller.setCommandeData(commande);

            Stage stage;
            if (event != null) {
                stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            } else {
                stage = (Stage) tableView.getScene().getWindow();
            }
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void gotocommande(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Views/CommandeView.fxml"));
            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToCreecommande(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Views/CreeCommandeView.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Créer une nouvelle commande");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
