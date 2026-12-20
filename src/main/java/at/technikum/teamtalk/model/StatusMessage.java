package at.technikum.teamtalk.model;

public class StatusMessage extends Message {
    static final String TYPE = "STATUS";

    private final UserStatus status;

    public StatusMessage(String sender, UserStatus status) {
        super(sender);
        this.status = status;
    }

    public UserStatus getStatus() {
        return status;
    }

    @Override
    protected String getType() {
        return TYPE;
    }

    @Override
    protected String getPayload() {
        return status.name();
    }
}
