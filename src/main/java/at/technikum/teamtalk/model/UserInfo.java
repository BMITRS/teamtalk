package at.technikum.teamtalk.model;

public class UserInfo {
    private final String name;
    private final UserStatus status;

    public UserInfo(String name, UserStatus status) {
        this.name = name;
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public UserStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return name + " (" + status + ")";
    }
}
