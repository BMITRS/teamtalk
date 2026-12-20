package at.technikum.teamtalk.model;

public class LogoutMessage extends Message {
    static final String TYPE = "LOGOUT";

    public LogoutMessage(String sender) {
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
