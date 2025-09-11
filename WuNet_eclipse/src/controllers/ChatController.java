package controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import utils.ChatManager;

public class ChatController {
    @FXML private ListView<String> chatListView;
    @FXML private TextField messageField;
    @FXML private Button sendButton;

    private String username;
    private String recipient; // null = public chat

    public void setUsername(String username) {
        this.username = username;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    @FXML
    private void initialize() {
        refreshMessages();

        // Refresh messages periodically
        Thread refresher = new Thread(() -> {
            try {
                while (true) {
                    Platform.runLater(this::refreshMessages);
                    Thread.sleep(2000);
                }
            } catch (InterruptedException ignored) {}
        });
        refresher.setDaemon(true);
        refresher.start();
    }

    @FXML
    private void handleSendMessage() {
        String text = messageField.getText().trim();
        if (!text.isEmpty()) {
            ChatManager.addMessage(username, recipient, text);
            messageField.clear();
            refreshMessages();
        }
    }

    private void refreshMessages() {
        chatListView.getItems().setAll(ChatManager.getMessages());
    }
}
