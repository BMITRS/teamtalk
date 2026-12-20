package at.technikum.teamtalk.model;

public enum UserStatus {
    ONLINE("Online"),
    AWAY("Abwesend"),
    BUSY("Beschäftigt");

    private final String displayName;

    UserStatus(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
