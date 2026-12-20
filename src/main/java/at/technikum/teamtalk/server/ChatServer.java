package at.technikum.teamtalk.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    public static final int PORT = 4711;

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("TeamTalk-Server läuft auf Port " + PORT);
            while (true) {
                Socket client = serverSocket.accept();
                System.out.println("Client verbunden: " + client.getInetAddress());
            }
        } catch (IOException e) {
            System.out.println("Server konnte nicht gestartet werden: " + e.getMessage());
        }
    }
}
