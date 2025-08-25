package controllers;

import java.util.HashSet;
import java.util.Set;

public class ConnectedUsersManager {
    private static final Set<String> connectedUsers = new HashSet<>();

    public static void addUser(String username) {
        connectedUsers.add(username);
    }

    public static Set<String> getConnectedUsers() {
        return connectedUsers;
    }
}
