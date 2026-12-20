package at.technikum.teamtalk.client;

import at.technikum.teamtalk.model.ErrorMessage;
import at.technikum.teamtalk.model.LoginMessage;
import at.technikum.teamtalk.model.LogoutMessage;
import at.technikum.teamtalk.model.Message;
import at.technikum.teamtalk.model.StatusMessage;
import at.technikum.teamtalk.model.UserInfo;
import at.technikum.teamtalk.model.UserListMessage;
import at.technikum.teamtalk.model.UserStatus;
import at.technikum.teamtalk.server.ChatServer;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

import java.io.IOException;
import java.util.Optional;

public class ChatController {
    @FXML private Label lbl_user;
    @FXML private ComboBox<UserStatus> cmb_status;
    @FXML private ListView<UserInfo> list_users;
    @FXML private TextArea txt_chat;
    @FXML private TextField txt_message;

    private final ObservableList<UserInfo> onlineUsers = FXCollections.observableArrayList();
    private ServerConnection connection;
    private String userName;
    private boolean loggedIn;

    @FXML
    private void initialize() {
        list_users.setItems(onlineUsers);
        cmb_status.getItems().setAll(UserStatus.values());
        cmb_status.setValue(UserStatus.ONLINE);
        cmb_status.setDisable(true);
    }

    public void askForNameAndLogin() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("TeamTalk");
        dialog.setHeaderText("Anmelden");
        dialog.setContentText("Dein Name:");
        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) {
            Platform.exit();
            return;
        }
        String name = result.get().trim();
        if (!Message.isValidName(name)) {
            showError("Der Name darf nicht leer sein und keines der Zeichen | , : enthalten.");
            askForNameAndLogin();
            return;
        }
        if (!login(name)) {
            askForNameAndLogin();
        }
    }

    private boolean login(String name) {
        try {
            connection = new ServerConnection("localhost", ChatServer.PORT);
        } catch (IOException e) {
            showError("Der Server ist nicht erreichbar. Läuft der TeamTalk-Server?");
            return false;
        }
        userName = name;
        connection.startListening(this::onMessage, this::onDisconnected);
        connection.send(new LoginMessage(name));
        return true;
    }

    private void onMessage(Message message) {
        if (message instanceof UserListMessage userList) {
            if (!loggedIn) {
                loggedIn = true;
                lbl_user.setText("Angemeldet als " + userName);
                cmb_status.setDisable(false);
            }
            onlineUsers.setAll(userList.getUsers().stream()
                    .filter(user -> !user.getName().equals(userName))
                    .toList());
        } else if (message instanceof ErrorMessage error) {
            showError(error.getText());
        }
    }

    private void onDisconnected() {
        boolean wasLoggedIn = loggedIn;
        loggedIn = false;
        connection = null;
        onlineUsers.clear();
        lbl_user.setText("Nicht verbunden");
        cmb_status.setDisable(true);
        if (wasLoggedIn) {
            showError("Die Verbindung zum Server wurde getrennt.");
        } else {
            askForNameAndLogin();
        }
    }

    @FXML
    private void onStatusChanged() {
        if (loggedIn && cmb_status.getValue() != null) {
            connection.send(new StatusMessage(userName, cmb_status.getValue()));
        }
    }

    @FXML
    private void onSend() {
    }

    public void disconnect() {
        if (connection != null) {
            if (loggedIn) {
                connection.send(new LogoutMessage(userName));
            }
            connection.close();
        }
    }

    private void showError(String text) {
        Alert alert = new Alert(Alert.AlertType.ERROR, text);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
