import java.util.Objects;
/**
 *
 * An interface for our Message class
 *
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Dewswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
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

    public boolean getMessageIsPic();
    public void setMessageIsPic(boolean messageIsPic);
}