package at.technikum.teamtalk.client;

import at.technikum.teamtalk.model.LoginMessage;
import at.technikum.teamtalk.model.PrivateChatMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class ChatClient implements AutoCloseable {
    private final String host;
    private final int port;
    private final Consumer<String> onMessage;
    private final Consumer<String> onError;

    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String name;
    private volatile boolean closing;

    public ChatClient(String host, int port, Consumer<String> onMessage, Consumer<String> onError) {
        this.host = host;
        this.port = port;
        this.onMessage = onMessage;
        this.onError = onError;
    }

    public void connect(String name) throws IOException {
        this.name = name;
        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        writer = new PrintWriter(socket.getOutputStream(), true);
        writer.println(new LoginMessage(name).toProtocol());

        Thread receiveThread = new Thread(this::receive, "teamtalk-receiver");
        receiveThread.setDaemon(true);
        receiveThread.start();
    }

    public void sendPrivateMessage(String recipient, String text) {
        if (writer != null) {
            writer.println(new PrivateChatMessage(name, recipient, text).toProtocol());
            if (writer.checkError()) {
                onError.accept("Nachricht konnte nicht gesendet werden.");
            }
        }
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    private void receive() {
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                onMessage.accept(line);
            }
            if (!closing) {
                onError.accept("Verbindung zum Server wurde getrennt.");
            }
        } catch (IOException e) {
            if (!closing && !isClosed()) {
                onError.accept("Verbindungsabbruch: " + e.getMessage());
            }
        }
    }

    private boolean isClosed() {
        return socket == null || socket.isClosed();
    }

    @Override
    public void close() {
        closing = true;
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException e) {
                onError.accept("Fehler beim Schließen der Verbindung: " + e.getMessage());
            }
        }
    }
}
