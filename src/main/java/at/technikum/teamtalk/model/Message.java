package at.technikum.teamtalk.model;

public abstract class Message {
    protected static final String SEPARATOR = "|";

    private final String sender;

    protected Message(String sender) {
        this.sender = sender;
    }

    public String getSender() {
        return sender;
    }

    protected abstract String getType();

    protected abstract String getPayload();

    public String toProtocol() {
        return getType() + SEPARATOR + sender + SEPARATOR + getPayload();
    }

    public static Message parse(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Leere Nachricht");
        }
        String[] parts = line.split("\\|", 3);
        if (parts.length < 3) {
            throw new IllegalArgumentException("Ungültige Nachricht: " + line);
        }
        String type = parts[0];
        String sender = parts[1];
        String payload = parts[2];
        switch (type) {
            case LoginMessage.TYPE:
                return new LoginMessage(sender);
            case LogoutMessage.TYPE:
                return new LogoutMessage(sender);
            case StatusMessage.TYPE:
                return new StatusMessage(sender, UserStatus.valueOf(payload));
            case UserListMessage.TYPE:
                return UserListMessage.fromPayload(payload);
            case ErrorMessage.TYPE:
                return new ErrorMessage(payload);
            default:
                throw new IllegalArgumentException("Unbekannter Nachrichtentyp: " + type);
        }
    }

    public static boolean isValidName(String name) {
        return name != null && !name.isBlank() && !name.contains(SEPARATOR) && !name.contains(",") && !name.contains(":");
    }

    @Override
    public String toString() {
        return toProtocol();
    }
}
