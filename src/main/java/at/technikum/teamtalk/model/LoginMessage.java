package at.technikum.teamtalk.model;

public class LoginMessage extends Message {
    static final String TYPE = "LOGIN";

    public LoginMessage(String sender) {
        super(sender);
    }

    @Override
    protected String getType() {
        return TYPE;
    }

    @Override
    protected String getPayload() {
        return "";
    }
}
