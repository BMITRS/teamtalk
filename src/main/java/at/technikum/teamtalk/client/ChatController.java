package at.technikum.teamtalk.client;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class ChatController {
    @FXML private ListView<String> list_users;
    @FXML private TextArea txt_chat;
    @FXML private TextField txt_message;

    @FXML
    private void onSend() {
    }
}
