
/**
 * A class for our message object in contains all the info of what our user wants to write and then is attributed to the
 * user
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
public class Message {
    private int id;
    private String sender; // UserID of sender
    private String receiver; // UserID of receiver
    private String message;
    private boolean messageIsPic;

    public Message(int id, String sender, String receiver, String message, boolean isPic) {
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
        this.messageIsPic = isPic;
    }

    public Message(String sender, String reciever, String message, boolean isPic) {
        this.sender = sender;
        this.receiver = reciever;
        this.message = message;
        this.messageIsPic = isPic;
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
        String s = "%d;%s;%s;%s;%b";
        return String.format(s, id, sender, receiver, message, messageIsPic);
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

    public boolean getMessageIsPic() {return messageIsPic;}

    public void setMessageIsPic(boolean messageIsPic) {this.messageIsPic = messageIsPic;}
}