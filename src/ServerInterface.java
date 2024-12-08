import java.util.ArrayList;

/**
 * ServerInterface
 * It's an interface for the server
 * It has optimized the run method.
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public interface ServerInterface {
    void run();

    User getUser(ArrayList<User> users, String username);
}
