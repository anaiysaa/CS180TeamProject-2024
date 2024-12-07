import java.util.Base64;

/**
 * Message
 * Class that stores message information, has methods to encode
 * and decode photo information, and formats message information
 * according to database reader standards
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public class Message implements MessageInterface {
    private int id;
    private String sender; // UserID of sender
    private String receiver; // UserID of receiver
    private String message;
    private String photo; // Base64 encoded photo

    public Message(int id, String sender, String receiver, String message) {
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
        this.photo = "None"; //message has no photo
    }

    public Message(int id, String sender, String receiver, String message, byte[] photoBytes) {
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
        encodePhoto(photoBytes);

    }

    public Message(int id, String sender, String receiver, String message, String photo) {
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
        if (photo == null) {
            this.photo = "None";
        } else {
            this.photo = photo;
        }

    }

    public Message(String sender, String receiver, String message) {
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
        this.photo = "None";
    }

    public Message(String sender, String receiver, String message, byte[] photoBytes) {
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
        encodePhoto(photoBytes);
    }

    public Message(String sender, String receiver, String message, String photo) {
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
        if (photo == null) {
            this.photo = "None";
        } else {
            this.photo = photo;
        }

    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Message message1 = (Message) o;
        return sender.equals(message1.sender) && receiver.equals(message1.receiver) && message.equals(message1.message);
    }

    @Override
    public String toString() {
        String s = "%d;%s;%s;%s;%s".replace(";", Constant.SPLITTER);
        if (photo == null) {
            this.photo = "None";
        }
        return String.format(s, id, sender, receiver, message, photo);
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

    //photo methods
    public void encodePhoto(byte[] photoBytes) {
        this.photo = Base64.getEncoder().encodeToString(photoBytes);
    }

    public byte[] decodePhoto() {
        return photo != null ? Base64.getDecoder().decode(photo) : null;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) { //set to already encoded string
        this.photo = photo;
    }
}