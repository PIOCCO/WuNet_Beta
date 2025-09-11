package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import models.Utilisateur;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class ConnectedUsersController {

    // ====== UI Elements from FXML ======
    @FXML private ListView<String> usersListView;
    @FXML private Label sessionLabel;

    @FXML private TextField searchField;
    @FXML private CheckBox chkAdmin;
    @FXML private CheckBox chkAgent;
    @FXML private CheckBox chkTechnicien;

    @FXML private TextField detailUsername;
    @FXML private ComboBox<String> detailRole;   // ComboBox instead of TextField
    @FXML private TextField detailStatus;

    @FXML private Label statusLabel;
    @FXML private ListView<String> chatListView;
    @FXML private Label connectedCountLabel;

    @FXML private Button btnAddUser;
    @FXML private Button btnRemoveUser;
    @FXML private Button btnModifyUser;
    @FXML private Button btnRefresh;
    @FXML private Button btnLogout;
    @FXML private Button btnSendMessage;

    // ====== Data ======
    private ObservableList<Utilisateur> allUsers = FXCollections.observableArrayList();
    private FilteredList<Utilisateur> filteredUsers;

    // ====== Initialization ======
    public void initialize() {
        // Demo users
        allUsers.addAll(
                new Utilisateur("Ahmed", "0000", "Admin"),
                new Utilisateur("01", "1111", "Agent"),
                new Utilisateur("02", "1212", "Technicien")
        );

        filteredUsers = new FilteredList<>(allUsers, p -> true);
        usersListView.setItems(FXCollections.observableArrayList(
                filteredUsers.stream().map(this::formatUser).toList()
        ));

        // Fill role ComboBox
        detailRole.setItems(FXCollections.observableArrayList("Admin", "Agent", "Technicien"));

        // Listeners
        searchField.textProperty().addListener((obs, oldV, newV) -> applyFilters());
        chkAdmin.selectedProperty().addListener((obs, oldV, newV) -> applyFilters());
        chkAgent.selectedProperty().addListener((obs, oldV, newV) -> applyFilters());
        chkTechnicien.selectedProperty().addListener((obs, oldV, newV) -> applyFilters());

        usersListView.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> showUserDetails(newV));

        updateStatus("Ready");
        updateCount();
    }

    // ====== Utility Methods ======
    private String formatUser(Utilisateur u) {
        return u.getUsername() + " (" + u.getRole() + ")";
    }

    private void refreshList() {
        usersListView.setItems(FXCollections.observableArrayList(
                filteredUsers.stream().map(this::formatUser).toList()
        ));
        updateCount();
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
    }

    private void updateCount() {
        connectedCountLabel.setText("Total Connected: " + filteredUsers.size());
    }

    // ====== Filters ======
    private void applyFilters() {
        String search = searchField.getText().toLowerCase();

        filteredUsers.setPredicate(user -> {
            boolean matchesSearch = user.getUsername().toLowerCase().contains(search);

            boolean matchesRole =
                (chkAdmin.isSelected() && user.getRole().equals("Admin")) ||
                (chkAgent.isSelected() && user.getRole().equals("Agent")) ||
                (chkTechnicien.isSelected() && user.getRole().equals("Technicien"));

            // If no role filter selected → allow all roles
            if (!chkAdmin.isSelected() && !chkAgent.isSelected() && !chkTechnicien.isSelected()) {
                matchesRole = true;
            }

            return matchesSearch && matchesRole;
        });

        refreshList();
        updateStatus("Filters applied");
    }

    // ====== User Details ======
    private void showUserDetails(String formattedUser) {
        if (formattedUser == null) {
            detailUsername.clear();
            detailRole.getSelectionModel().clearSelection();
            detailStatus.clear();
            return;
        }

        // Extract real user
        Utilisateur user = allUsers.stream()
                .filter(u -> formattedUser.equals(formatUser(u)))
                .findFirst()
                .orElse(null);

        if (user != null) {
            detailUsername.setText(user.getUsername());
            detailRole.setValue(user.getRole());
            detailStatus.setText("Online ✅");
        }
    }

    // ====== Buttons ======
    @FXML
    private void handleAddUser() {
        Utilisateur u = new Utilisateur("NewUser" + (allUsers.size()+1), "0000", "Agent");
        allUsers.add(u);
        applyFilters();
        updateStatus("User added: " + u.getUsername());
    }

    @FXML
    private void handleRemoveUser() {
        String selected = usersListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            allUsers.removeIf(u -> formatUser(u).equals(selected));
            applyFilters();
            updateStatus("User removed: " + selected);
        } else {
            updateStatus("No user selected to remove");
        }
    }

    @FXML
    private void handleModifyUser() {
        String selected = usersListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            updateStatus("No user selected for modification");
            return;
        }

        // Find the actual user object
        Utilisateur user = allUsers.stream()
                .filter(u -> formatUser(u).equals(selected))
                .findFirst()
                .orElse(null);

        if (user != null) {
            String newUsername = detailUsername.getText().trim();
            String newRole = detailRole.getValue();

            if (!newUsername.isEmpty()) {
                user.setUsername(newUsername);
            }
            if (newRole != null && !newRole.isEmpty()) {
                user.setRole(newRole);
            }

            applyFilters();
            updateStatus("User modified: " + user.getUsername());
        }
    }

    @FXML
    private void handleRefresh() {
        applyFilters();
        updateStatus("List refreshed");
    }

    @FXML
    private void handleLogout() {
        updateStatus("Logged out");
        // TODO: implement real logout logic
    }
    
    @FXML
    public void goToChat() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/ChatView.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            ChatController chatController = loader.getController();
            
            String selected = usersListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                String username = selected.split(" ")[0];
                chatController.setUsername(username);
            }
            stage.setTitle("Chat with " + selected);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            updateStatus("Failed to open chat");
        }
    }



    @FXML
    private void handleSendMessage() {
        String selected = usersListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            updateStatus("No user selected to message");
            return;
        }

        // Popup dialog to type the message
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Send Message");
        dialog.setHeaderText("Send message to " + selected);
        dialog.setContentText("Message:");

        dialog.showAndWait().ifPresent(message -> {
            if (!message.trim().isEmpty()) {
                // Here you would implement actual sending logic
                // For now, just show in status
                updateStatus("Message sent to " + selected + ": " + message);
            } else {
                updateStatus("No message entered");
            }
        });
    }

    // ====== External Access ======
    public void addUser(Utilisateur user) {
        allUsers.add(user);
        applyFilters();
    }

    public void removeUser(Utilisateur user) {
        allUsers.remove(user);
        applyFilters();
    }
}
