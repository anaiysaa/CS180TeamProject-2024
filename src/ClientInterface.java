import java.util.ArrayList;

/**
 * An interface for our Client with the run methods
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
interface ClientInterface {
    public void run();

    public boolean exit();
    public boolean register(String username, String password);
    public boolean login(String username, String password);
    public ArrayList<Message>[] getMessages();
    public boolean sendMessage(Message m);
    public boolean deleteMessage(int id);
    public ArrayList<User> searchUser(String query);
    public User getUser();
}