package utils;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatManager {
    // Store messages in memory
    private static final List<String> messages = new CopyOnWriteArrayList<>();

    // Group or private message
    public static void addMessage(String sender, String recipient, String message) {
        if (recipient != null && !recipient.isEmpty()) {
            messages.add(sender + " ➝ " + recipient + ": " + message);
        } else {
            messages.add(sender + ": " + message);
        }
    }

    public static List<String> getMessages() {
        return messages;
    }
}
