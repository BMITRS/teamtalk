package at.technikum.teamtalk.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    public static final int PORT = 4711;

    public static void main(String[] args) {
        UserRegistry registry = new UserRegistry();
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("TeamTalk-Server läuft auf Port " + PORT);
            while (true) {
                Socket client = serverSocket.accept();
                Thread thread = new Thread(new ClientHandler(client, registry));
                thread.setDaemon(true);
                thread.start();
            }
        } catch (IOException e) {
            System.out.println("Server konnte nicht gestartet werden: " + e.getMessage());
        }
    }
}
