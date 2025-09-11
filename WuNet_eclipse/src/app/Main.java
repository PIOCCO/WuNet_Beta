package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.List;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;
import utils.ChatManager;




import com.sun.net.httpserver.HttpServer;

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

                // Example query: list tables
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
        // Start HTTP server in a background thread
        new Thread(() -> {
            try {
                HttpServer server = HttpServer.create(new InetSocketAddress(9090), 0);

                // Root endpoint
                server.createContext("/", exchange -> {
                    String response = "<h1>JavaFX app + SQLite is running!</h1>";
                    exchange.sendResponseHeaders(200, response.getBytes().length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(response.getBytes());
                    }
                });
                server.createContext("/login", exchange -> {
                    if ("POST".equals(exchange.getRequestMethod())) {
                        // Parse body (username & password)
                        String body = new String(exchange.getRequestBody().readAllBytes());
                        System.out.println("Login request: " + body);

                        // TODO: validate against SQLite users table
                        String response = "{\"status\":\"ok\",\"message\":\"Login successful\"}";
                        exchange.getResponseHeaders().add("Content-Type", "application/json");
                        exchange.sendResponseHeaders(200, response.getBytes().length);
                        try (OutputStream os = exchange.getResponseBody()) {
                            os.write(response.getBytes());
                        }
                    } else {
                        exchange.sendResponseHeaders(405, -1); // Method Not Allowed
                    }
                });
                
                server.createContext("/sendMessage", exchange -> {
                    if ("POST".equals(exchange.getRequestMethod())) {
                        String body = new String(exchange.getRequestBody().readAllBytes());
                        String[] parts = body.split("&");
                        String username = parts[0].split("=")[1];
                        String message = parts[1].split("=")[1];

                        utils.ChatManager.addMessage(username, message, "all"); 

                        String response = "{\"status\":\"ok\"}";
                        exchange.getResponseHeaders().add("Content-Type", "application/json");
                        exchange.sendResponseHeaders(200, response.getBytes().length);
                        try (OutputStream os = exchange.getResponseBody()) {
                            os.write(response.getBytes());
                        }
                    } else {
                        exchange.sendResponseHeaders(405, -1);
                    }
                });

                server.createContext("/getMessages", exchange -> {
                    StringBuilder sb = new StringBuilder("[");
                    List<String> msgs = utils.ChatManager.getMessages();
                    for (int i = 0; i < msgs.size(); i++) {
                        sb.append("\"").append(msgs.get(i)).append("\"");
                        if (i < msgs.size() - 1) sb.append(",");
                    }
                    sb.append("]");

                    String response = sb.toString();
                    exchange.getResponseHeaders().add("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, response.getBytes().length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(response.getBytes());
                    }
                });

                // Example: users endpoint (static for now)
                server.createContext("/users", exchange -> {
                    String response = "[{\"id\":1, \"username\":\"admin\"}]";
                    exchange.getResponseHeaders().add("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, response.getBytes().length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(response.getBytes());
                    }
                });
                	
                server.start();
                System.out.println("HTTP server running at http://localhost:9090/");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        // Launch JavaFX GUI
        launch(args);
    }
}
