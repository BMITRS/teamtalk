package at.technikum.teamtalk.client;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ChatController {
    @FXML
    private TextField txt_name;

    @FXML
    private Button btn_connect;

    @FXML
    private VBox chat_area;

    @FXML
    private ListView<String> list_users;

    @FXML
    private Label lbl_partner;

    @FXML
    private TextArea txt_chat;

    @FXML
    private TextField txt_message;

    @FXML
    private Button btn_send;

    @FXML
    private Label lbl_status;

    private final Map<String, ObservableList<String>> chatHistories = new HashMap<>();
    private ChatClient chatClient;
    private String currentPartner;
    private String ownName;

    @FXML
    private void initialize() {
        chat_area.setDisable(true);
        btn_send.setDisable(true);
        list_users.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            currentPartner = newValue;
            lbl_partner.setText(newValue == null ? "Kein Chatpartner ausgewählt" : newValue);
            showHistory(newValue);
            updateSendState();
        });
        txt_message.textProperty().addListener((observable, oldValue, newValue) -> updateSendState());
    }

    @FXML
    private void onConnect() {
        String name = txt_name.getText().trim();
        if (name.isEmpty()) {
            showStatus("Bitte einen Namen eingeben.");
            txt_name.requestFocus();
            return;
        }

        ownName = name;
        btn_connect.setDisable(true);
        txt_name.setDisable(true);
        showStatus("Verbindung wird hergestellt...");

        chatClient = new ChatClient("localhost", 4711,
                line -> Platform.runLater(() -> handleServerLine(line)),
                error -> Platform.runLater(() -> showStatus(error)));

        Thread connectThread = new Thread(() -> {
            try {
                chatClient.connect(name);
                Platform.runLater(() -> {
                    chat_area.setDisable(false);
                    showStatus("Verbunden als " + name);
                });
            } catch (IOException e) {
                Platform.runLater(() -> {
                    btn_connect.setDisable(false);
                    txt_name.setDisable(false);
                    chat_area.setDisable(true);
                    showStatus("Server nicht erreichbar: " + e.getMessage());
                });
            }
        }, "teamtalk-connect");
        connectThread.setDaemon(true);
        connectThread.start();
    }

    @FXML
    private void onSend() {
        String text = txt_message.getText().trim();
        if (currentPartner == null || text.isEmpty()) {
            updateSendState();
            return;
        }
        if (chatClient == null || !chatClient.isConnected()) {
            showStatus("Keine aktive Verbindung zum Server.");
            return;
        }

        chatClient.sendPrivateMessage(currentPartner, text);
        history(currentPartner).add("Ich: " + text);
        showHistory(currentPartner);
        txt_message.clear();
        updateSendState();
    }

    private void handleServerLine(String line) {
        if (line.startsWith("USERS|")) {
            ObservableList<String> users = FXCollections.observableArrayList();
            String value = line.substring("USERS|".length()).trim();
            if (!value.isEmpty()) {
                for (String name : value.split(",")) {
                    if (!name.trim().isEmpty() && !name.trim().equals(ownName)) {
                        users.add(name.trim());
                    }
                }
            }
            list_users.setItems(users);
            if (currentPartner != null && !users.contains(currentPartner)) {
                currentPartner = null;
                lbl_partner.setText("Kein Chatpartner ausgewählt");
                txt_chat.clear();
                updateSendState();
            }
            return;
        }

        if (line.startsWith("PRIVATE|")) {
            String[] parts = line.split("\\|", 4);
            if (parts.length == 4) {
                String sender = parts[1];
                history(sender).add(sender + ": " + parts[3]);
                if (sender.equals(currentPartner)) {
                    showHistory(sender);
                }
            }
            return;
        }

        if (line.startsWith("ERROR|")) {
            String message = line.substring("ERROR|".length());
            showStatus(message);
            if (message.contains("Name ist nicht verfügbar")) {
                btn_connect.setDisable(false);
                txt_name.setDisable(false);
                chat_area.setDisable(true);
            }
        }
    }

    private ObservableList<String> history(String partner) {
        return chatHistories.computeIfAbsent(partner, key -> FXCollections.observableArrayList());
    }

    private void showHistory(String partner) {
        if (partner == null) {
            txt_chat.clear();
            return;
        }
        txt_chat.setText(String.join("\n", history(partner)));
        txt_chat.positionCaret(txt_chat.getLength());
    }

    private void updateSendState() {
        boolean enabled = !chat_area.isDisabled()
                && currentPartner != null
                && !txt_message.getText().trim().isEmpty()
                && chatClient != null
                && chatClient.isConnected();
        btn_send.setDisable(!enabled);
    }

    private void showStatus(String message) {
        lbl_status.setText(message);
    }

    public void close() {
        if (chatClient != null) {
            chatClient.close();
        }
    }
}