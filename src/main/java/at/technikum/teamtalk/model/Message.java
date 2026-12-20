package at.technikum.teamtalk.model;

public abstract class Message {
    private final String sender;

    protected Message(String sender) {
        this.sender = sender;
    }

    public String getSender() {
        return sender;
    }

    public abstract String toProtocol();
}
