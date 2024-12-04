import java.util.ArrayList;

/**
 * An interface for our Client with the run methods
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 17 2024
 */
interface ClientInterface {
    boolean exit();

    boolean register(String username, String password);

    boolean login(String username, String password);

    ArrayList<Message>[] getMessages();

    boolean sendMessage(String sender, String receiver, String message, byte[] photo);

    boolean deleteMessage(int id);

    ArrayList<User> searchUser(String query);

    User getUser();

    public User stringToUserHelper(String rawUserData);

    ArrayList<User> convertUsers(String rawData);

    String[] toStringArray(String data);
}


