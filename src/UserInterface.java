/**
 * UserInterface
 * Interface for the User class
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public interface UserInterface {
    @Override
    public String toString();

    String[] getBlocked();

    void setBlocked(String[] blocked);

    String[] getFriends();

    void setFriends(String[] friends);

    String getImage();

    void setImage(String image);

    String getPassword();

    void setPassword(String password);

    String getUsername();

    void setUsername(String username);

    void blockUser(String username);

    void addFriend(String username);

    void addBlocked(String username);

    boolean equals(Object o);

    void encodeImage(byte[] imageBytes);

    byte[] decodeImage();

    boolean isBlocked(String username);
}