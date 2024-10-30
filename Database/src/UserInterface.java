import java.util.Arrays;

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