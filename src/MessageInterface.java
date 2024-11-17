/**
 * An interface for our Message class
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Dewswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 17 2024
 */
public interface MessageInterface {
    boolean equals(Object o);

    String toString();

    int getId();

    void setId(int id);

    String getMessage();

    void setMessage(String message);

    String getReceiver();

    void setReceiver(String receiver);

    String getSender();

    void setSender(String sender);

    void encodePhoto(byte[] photoBytes);

    byte[] decodePhoto();

    String getPhoto();

    void setPhoto(String photo);
}