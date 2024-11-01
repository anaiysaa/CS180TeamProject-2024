import java.util.Arrays;
/**
 *
 * An interface for our User class has all necessary getter and setter.
 *
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Dewswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
public interface UserInterface {
    @Override
    public String toString();

    public int[] getBlocked();
    public void setBlocked(int[] blocked);

    public int[] getFriends();
    public void setFriends(int[] friends);

    public int getId();
    public void setId(int id);

    public String getImage();
    public void setImage(String image);

    public String getPassword();
    public void setPassword(String password);

    public String getUsername();
    public void setUsername(String username);
}