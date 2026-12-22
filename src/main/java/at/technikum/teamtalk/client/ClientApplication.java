package at.technikum.teamtalk.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ClientApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("chat-view.fxml"));
        stage.setTitle("TeamTalk");
        stage.setScene(new Scene(loader.load()));
        ChatController controller = loader.getController();
        stage.setOnCloseRequest(event -> controller.close());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}