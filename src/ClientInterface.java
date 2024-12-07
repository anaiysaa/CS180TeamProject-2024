import java.util.ArrayList;

/**
 * ClientInterface
 * sets up interface for client class
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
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


