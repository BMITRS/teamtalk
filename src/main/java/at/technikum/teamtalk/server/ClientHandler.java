package at.technikum.teamtalk.server;

import at.technikum.teamtalk.model.ErrorMessage;
import at.technikum.teamtalk.model.LoginMessage;
import at.technikum.teamtalk.model.LogoutMessage;
import at.technikum.teamtalk.model.Message;
import at.technikum.teamtalk.model.StatusMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final UserRegistry registry;
    private PrintWriter out;
    private String name;

    public ClientHandler(Socket socket, UserRegistry registry) {
        this.socket = socket;
        this.registry = registry;
    }

    @Override
    public void run() {
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            String line;
            while ((line = in.readLine()) != null) {
                if (!handle(line)) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Verbindung zu " + describe() + " unterbrochen: " + e.getMessage());
        } finally {
            if (name != null) {
                registry.unregister(name);
                System.out.println(name + " hat sich abgemeldet");
            }
        }
    }

    private boolean handle(String line) {
        Message message;
        try {
            message = Message.parse(line);
        } catch (IllegalArgumentException e) {
            send(new ErrorMessage("Nachricht nicht verstanden"));
            return true;
        }

        if (name == null) {
            return handleLogin(message);
        }
        if (message instanceof StatusMessage statusMessage) {
            registry.setStatus(name, statusMessage.getStatus());
        } else if (message instanceof LogoutMessage) {
            return false;
        }
        return true;
    }

    private boolean handleLogin(Message message) {
        if (!(message instanceof LoginMessage)) {
            send(new ErrorMessage("Bitte zuerst anmelden"));
            return true;
        }
        String requested = message.getSender();
        if (!Message.isValidName(requested)) {
            send(new ErrorMessage("Ungültiger Name"));
            return false;
        }
        if (!registry.register(requested, this)) {
            send(new ErrorMessage("Der Name " + requested + " ist bereits angemeldet"));
            return false;
        }
        name = requested;
        System.out.println(name + " hat sich angemeldet (" + socket.getInetAddress() + ")");
        return true;
    }

    public synchronized void send(Message message) {
        if (out != null) {
            out.println(message.toProtocol());
        }
    }

    private String describe() {
        return name != null ? name : socket.getInetAddress().toString();
    }
}
