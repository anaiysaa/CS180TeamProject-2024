import java.util.Objects;

public class Message {
    private int id; // TODO: Implement message ID
    private String sender; // UserID of sender
    private String receiver; // UserID of receiver
    private String message;

    public Message(int id, String sender, String reciever, String message) {
        this.id = id;
        this.sender = sender;
        this.receiver = reciever;
        this.message = message;
    }

    public Message(String sender, String reciever, String message) {
        // TODO: Get last ID and add 1
        this.sender = sender;
        this.receiver = reciever;
        this.message = message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Message message1 = (Message) o;
        return id == message1.id && sender == message1.sender && receiver == message1.receiver && Objects.equals(message, message1.message);
    }

    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", sender=" + sender +
                ", receiver=" + receiver +
                ", message='" + message + '\'' +
                '}';
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }
}