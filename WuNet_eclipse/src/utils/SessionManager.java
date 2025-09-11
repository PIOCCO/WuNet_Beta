package utils;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import models.Utilisateur;

public class SessionManager {
    private static final ObservableList<Utilisateur> connectedUsers =
            FXCollections.observableArrayList();

    public static void addUser(Utilisateur user) {
        user.setStatus("Online");
        connectedUsers.add(user);
    }

    public static void removeUser(Utilisateur user) {
        user.setStatus("Offline");
        connectedUsers.remove(user);
    }

    public static ObservableList<Utilisateur> getConnectedUsers() {
        return connectedUsers;
    }
}
