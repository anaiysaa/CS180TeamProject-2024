import java.util.Objects;

public interface MessageInterface {
    public boolean equals(Object o);

    @Override
    public String toString();

    public int getId();
    public void setId(int id);

    public String getMessage();
    public void setMessage(String message);

    public int getReceiver();
    public void setReceiver(int receiver);

    public int getSender();
    public void setSender(int sender);
}