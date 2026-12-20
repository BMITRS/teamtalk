package at.technikum.teamtalk.model;

public class ErrorMessage extends Message {
    static final String TYPE = "ERROR";

    private final String text;

    public ErrorMessage(String text) {
        super(UserListMessage.SERVER);
        this.text = text;
    }

    public String getText() {
        return text;
    }

    @Override
    protected String getType() {
        return TYPE;
    }

    @Override
    protected String getPayload() {
        return text;
    }
}
