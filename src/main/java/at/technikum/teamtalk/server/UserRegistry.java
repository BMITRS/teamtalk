package at.technikum.teamtalk.server;

import at.technikum.teamtalk.model.Message;
import at.technikum.teamtalk.model.UserInfo;
import at.technikum.teamtalk.model.UserListMessage;
import at.technikum.teamtalk.model.UserStatus;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserRegistry {
    private final Map<String, ClientHandler> clients = new LinkedHashMap<>();
    private final Map<String, UserStatus> statuses = new LinkedHashMap<>();

    public synchronized boolean register(String name, ClientHandler handler) {
        if (clients.containsKey(name)) {
            return false;
        }
        clients.put(name, handler);
        statuses.put(name, UserStatus.ONLINE);
        broadcastUserList();
        return true;
    }

    public synchronized void unregister(String name) {
        if (clients.remove(name) != null) {
            statuses.remove(name);
            broadcastUserList();
        }
    }

    public synchronized void setStatus(String name, UserStatus status) {
        if (statuses.containsKey(name)) {
            statuses.put(name, status);
            broadcastUserList();
        }
    }

    private void broadcastUserList() {
        List<UserInfo> users = new ArrayList<>();
        for (Map.Entry<String, UserStatus> entry : statuses.entrySet()) {
            users.add(new UserInfo(entry.getKey(), entry.getValue()));
        }
        broadcast(new UserListMessage(users));
    }

    private void broadcast(Message message) {
        for (ClientHandler handler : clients.values()) {
            handler.send(message);
        }
    }
}
