package at.technikum.teamtalk.model;

import java.util.ArrayList;
import java.util.List;

public class UserListMessage extends Message {
    static final String TYPE = "USERS";
    static final String SERVER = "server";

    private final List<UserInfo> users;

    public UserListMessage(List<UserInfo> users) {
        super(SERVER);
        this.users = new ArrayList<>(users);
    }

    public List<UserInfo> getUsers() {
        return new ArrayList<>(users);
    }

    @Override
    protected String getType() {
        return TYPE;
    }

    @Override
    protected String getPayload() {
        StringBuilder payload = new StringBuilder();
        for (UserInfo user : users) {
            if (payload.length() > 0) {
                payload.append(",");
            }
            payload.append(user.getName()).append(":").append(user.getStatus().name());
        }
        return payload.toString();
    }

    static UserListMessage fromPayload(String payload) {
        List<UserInfo> users = new ArrayList<>();
        if (!payload.isEmpty()) {
            for (String entry : payload.split(",")) {
                String[] parts = entry.split(":", 2);
                users.add(new UserInfo(parts[0], UserStatus.valueOf(parts[1])));
            }
        }
        return new UserListMessage(users);
    }
}
