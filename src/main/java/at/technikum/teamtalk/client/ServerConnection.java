package at.technikum.teamtalk.client;

import at.technikum.teamtalk.model.Message;
import javafx.application.Platform;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class ServerConnection {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private volatile boolean closed;

    public ServerConnection(String host, int port) throws IOException {
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    public synchronized void send(Message message) {
        out.println(message.toProtocol());
    }

    public void startListening(Consumer<Message> onMessage, Runnable onDisconnect) {
        Thread thread = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    receive(line, onMessage);
                }
            } catch (IOException e) {
                if (!closed) {
                    System.out.println("Verbindung unterbrochen: " + e.getMessage());
                }
            }
            if (!closed) {
                Platform.runLater(onDisconnect);
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void receive(String line, Consumer<Message> onMessage) {
        try {
            Message message = Message.parse(line);
            Platform.runLater(() -> onMessage.accept(message));
        } catch (IllegalArgumentException e) {
            System.out.println("Unbekannte Nachricht vom Server: " + line);
        }
    }

    public void close() {
        closed = true;
        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("Verbindung konnte nicht geschlossen werden: " + e.getMessage());
        }
    }
}
