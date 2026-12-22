package at.technikum.teamtalk.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {
    public static final int PORT = 4711;

    private static final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("TeamTalk-Server läuft auf Port " + PORT);
            while (true) {
                Socket client = serverSocket.accept();
                ClientHandler handler = new ClientHandler(client);
                Thread thread = new Thread(handler, "teamtalk-client");
                thread.setDaemon(true);
                thread.start();
            }
        } catch (IOException e) {
            System.out.println("Server konnte nicht gestartet werden: " + e.getMessage());
        }
    }

    private static void broadcastUsers() {
        String users = String.join(",", clients.keySet());
        for (ClientHandler client : clients.values()) {
            client.send("USERS|" + users);
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private BufferedReader reader;
        private PrintWriter writer;
        private String name;

        private ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                writer = new PrintWriter(socket.getOutputStream(), true);

                String line;
                while ((line = reader.readLine()) != null) {
                    handleLine(line);
                }
            } catch (IOException e) {
                System.out.println("Verbindung beendet: " + e.getMessage());
            } finally {
                if (name != null) {
                    clients.remove(name, this);
                    broadcastUsers();
                }
                try {
                    socket.close();
                } catch (IOException e) {
                    System.out.println("Socket konnte nicht geschlossen werden: " + e.getMessage());
                }
            }
        }

        private void handleLine(String line) {
            if (line.startsWith("LOGIN|")) {
                String requestedName = line.substring("LOGIN|".length()).trim();
                if (requestedName.isEmpty() || clients.putIfAbsent(requestedName, this) != null) {
                    send("ERROR|Name ist nicht verfügbar.");
                    return;
                }
                name = requestedName;
                broadcastUsers();
                return;
            }

            if (line.startsWith("PRIVATE|")) {
                String[] parts = line.split("\\|", 4);
                if (parts.length != 4) {
                    send("ERROR|Ungültige private Nachricht.");
                    return;
                }
                String recipient = parts[2];
                ClientHandler target = clients.get(recipient);
                if (target == null) {
                    send("ERROR|Empfänger ist nicht mehr online.");
                    return;
                }
                target.send("PRIVATE|" + name + "|" + recipient + "|" + parts[3]);
            }
        }

        private void send(String line) {
            if (writer != null) {
                writer.println(line);
            }
        }
    }
}