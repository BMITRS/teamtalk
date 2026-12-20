package at.technikum.teamtalk.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ClientApplication extends Application {
    private ChatController controller;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(ClientApplication.class.getResource("chat-view.fxml"));
        stage.setTitle("TeamTalk");
        stage.setScene(new Scene(loader.load()));
        controller = loader.getController();
        stage.show();
        controller.askForNameAndLogin();
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.disconnect();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
