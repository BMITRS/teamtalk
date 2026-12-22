package at.technikum.teamtalk.model;

public class PrivateChatMessage extends Message {
    private final String recipient;
    private final String text;

    public PrivateChatMessage(String sender, String recipient, String text) {
        super(sender);
        this.recipient = recipient;
        this.text = text;
    }

    @Override
    public String toProtocol() {
        return "PRIVATE|" + getSender() + "|" + recipient + "|" + text;
    }
}
