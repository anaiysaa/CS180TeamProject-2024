import java.util.ArrayList;

/**
 * An interface for our Database that contains reader and write methods
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Dewswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
public interface DatabaseReaderInterface {
    public ArrayList<User> readUsers();

    public ArrayList<Message> readMessages(); // TODO: Implement Message readMessages;
}