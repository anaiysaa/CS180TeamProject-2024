import java.util.ArrayList;

/**
 * An interface for our Database that contains reader and write methods
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Dewswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 17 2024
 */
public interface DatabaseReaderInterface {
    ArrayList<User> readUsers();

    ArrayList<Message> readMessages();

    void writeUsers();

    void writeMessages();

    boolean addUser(User user);

    boolean addUser(ArrayList<User> users);

    boolean addUser(String username, String password);

    boolean addUser(String username, String password, String image, String[] friends, String[] blocked);

    boolean addMessage(String sender, String receiver, String message);

    boolean deleteMessage(int messageID);

    String getUsersDatabasePath();

    String getMessageDatabasePath();

    ArrayList<User> getUsers();

    String[] toStringArray(String data);

    boolean addMessage(String sender, String receiver, String message, byte[] photoBytes);

    boolean addMessage(String sender, String receiver, String message, String photo);

    String encodeData(byte[] photoBytes);

    public byte[] decodePhoto(String photo);
}