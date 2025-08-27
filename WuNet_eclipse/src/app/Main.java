package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;

public class Main extends Application {

    // SQLite database file
    public static final String DB_URL = "jdbc:sqlite:Wunet.db";

    @Override
    public void start(Stage stage) throws Exception {
        // Connect to SQLite on startup
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                System.out.println("Connected to SQLite database: Wunet.db");

                // Example: Create a table if it doesn’t exist
                String createTable = "CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username TEXT NOT NULL," +
                        "password TEXT NOT NULL)";
                Statement stmt = conn.createStatement();
                stmt.execute(createTable);

                // Example query
                ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table'");
                while (rs.next()) {
                    System.out.println("Table: " + rs.getString("name"));
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to connect to SQLite");
            e.printStackTrace();
        }

        // Load your FXML UI
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Views/Authentification.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/resources/style.css").toExternalForm());

        stage.setTitle("Système de Réception de Matériel");
        stage.setScene(scene);

        // Maximize window
        stage.setMaximized(true);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
