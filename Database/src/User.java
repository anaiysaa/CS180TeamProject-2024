import java.util.Arrays;
/**
 *
 * This is our user class this makes our User object contain the necessary data that can be derived from data files
 * Getter and setter methods have also been implemented.
 *
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Dewswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
public class User {
    private int id;
    private String image;
    private String username;
    private String password;
    private int[] friends;
    private int[] blocked;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.id = getId(); //TODO: implement this
        this.friends = new int[0];
        this.blocked = new int[0];
    }

    public User(int id, String username, String password, String image,  int[] friends, int[] blocked) {
        this.id = id;
        this.username = username;
        this.image = image;
        this.password = password;
        this.friends = friends;
        this.blocked = blocked;
    }

    @Override
    public String toString() {
        return "User{" +
                "blocked=" + Arrays.toString(blocked) +
                ", id=" + id +
                ", image='" + image + '\'' +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", friends=" + Arrays.toString(friends) +
                '}';
    }

    public int[] getBlocked() {
        return blocked;
    }

    public void setBlocked(int[] blocked) {
        this.blocked = blocked;
    }

    public int[] getFriends() {
        return friends;
    }

    public void setFriends(int[] friends) {
        this.friends = friends;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}