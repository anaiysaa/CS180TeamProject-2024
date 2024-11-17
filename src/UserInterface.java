/**
 * An interface for our User class has all necessary getter and setter.
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Dewswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 17 2024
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

    void addFriend(String Username);

    void addBlocked(String Username);

    boolean equals(Object o);

    void encodeImage(byte[] imageBytes);

    byte[] decodeImage();

    boolean isBlocked(String username);


}