module at.technikum.teamtalk {
    requires javafx.controls;
    requires javafx.fxml;

    opens at.technikum.teamtalk.client to javafx.fxml;
    exports at.technikum.teamtalk.client;
    exports at.technikum.teamtalk.server;
    exports at.technikum.teamtalk.model;
}
