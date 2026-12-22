package at.technikum.teamtalk.model;

public class LoginMessage extends Message {
    public LoginMessage(String sender) {
        super(sender);
    }

    @Override
    public String toProtocol() {
        return "LOGIN|" + getSender();
    }
}

