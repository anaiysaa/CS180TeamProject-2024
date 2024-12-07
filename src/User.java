import java.util.Arrays;
import java.util.Base64;

/**
 * User
 * Class that stores and can edit user information including profile pictures,
 * username, password, and lists of friends/blocked. Formats user toString according
 * to database reader standards.
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public class User implements UserInterface {
    private String image;
    private String username;
    private String password;
    private String[] friends;
    private String[] blocked;

    public User(String username, String password, byte[] imageBytes) {
        this.username = username;
        this.password = password;
        this.friends = new String[0];
        this.blocked = new String[0];
        encodeImage(imageBytes); //encodes image into string and sets variable
    }

    public User(String username, String password, String image) {
        this.username = username;
        this.password = password;
        this.friends = new String[0];
        this.blocked = new String[0];
        if (image.equals("None")) {
            this.image = null;
        } else {
            this.image = image;
        }
    }

    //String image is an already encoded byte[] (not file path)
    public User(String username, String password, String image, String[] friends, String[] blocked) {
        this.username = username;
        this.image = image;
        if (image.equals("None")) {
            this.image = null;
        } else {
            this.image = image;
        }
        this.password = password;
        this.friends = friends;
        this.blocked = blocked;
    }

    public User(String username, String password, byte[] imageBytes, String[] friends, String[] blocked) {
        this.username = username;
        encodeImage(imageBytes); //encodes image into string and sets variable
        this.password = password;
        this.friends = friends;
        this.blocked = blocked;
    }

    public User(String username, String password, String[] friends, String[] blocked) {
        this.username = username;
        this.password = password;
        this.friends = friends;
        this.blocked = blocked;
        this.image = null;
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.friends = new String[0];
        this.blocked = new String[0];
        this.image = null;
    }

    @Override
    public String toString() {
        String s = "%s;%s;%s;%s;%s".replace(";", Constant.SPLITTER);
        String imageOut;
        if (image == null) {
            imageOut = "None";
        } else {
            imageOut = image;
        }
        return String.format(s, username, password, imageOut, Arrays.toString(friends).replace(", ", Constant.ARRAY_SPLITTER), Arrays.toString(blocked).replace(", ", Constant.ARRAY_SPLITTER));
    }

    public String[] getBlocked() {
        return blocked;
    }

    public void setBlocked(String[] newBlocked) {
        this.blocked = newBlocked;
    }

    public String[] getFriends() {
        return friends;
    }

    public void setFriends(String[] friends) {
        this.friends = friends;
    }

    public String getImage() {
        if (image == null) {
            this.image = "None";
        }
        return image;

    }

    public void setImage(String newImage) {
        this.image = newImage;
    }

    public void setImage(byte[] photoBytes) {
        encodeImage(photoBytes);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }

    public String getUsername() {
        return username.strip();
    }

    public void setUsername(String newUsername) {
        this.username = newUsername;
    }

    public void blockUser(String newUsername) {
        if (blocked.length == 0) {
            blocked = new String[]{newUsername};
            return;
        }
        if (newUsername == null || newUsername.isEmpty()) {
            return;
        }
        int n = this.getBlocked().length + 1;
        String[] newBlocked = new String[n];
        String[] blocked = getBlocked();
        System.arraycopy(blocked, 0, newBlocked, 0, blocked.length);
        newBlocked[n - 1] = newUsername;
        this.blocked = newBlocked;
    }

    public void addFriend(String friendName) {
        if (Arrays.asList(friends).contains(friendName))
            return;
        if (friends.length == 0) {
            friends = new String[]{friendName};
            return;
        }
        String[] newFriends = new String[this.friends.length + 1];
        System.arraycopy(this.friends, 0, newFriends, 0, this.friends.length);
        newFriends[this.friends.length] = friendName;
        this.friends = newFriends;
    }

    public void removeFriend(String friendName) {
        if (!Arrays.asList(friends).contains(friendName.strip())) {
            System.err.println("Could not find friend to remove");
            return;
        }
        String[] newFriends = new String[this.friends.length - 1];
        int index = 0;
        for (String friend : friends) {
            if (!friend.equals(friendName)) {
                newFriends[index] = friend;
                index++;
            }
        }
        this.friends = newFriends;
    }

    public void removeBlocked(String blockedName) {
//        removeFriend(blockedName.strip());
//        blocked = blocked[0].split(Constant.ARRAY_SPLITTER);
        if (!Arrays.asList(blocked).contains(blockedName))
            return;
        String[] newBlocked = new String[this.blocked.length - 1];
        int index = 0;
        for (String blocked : blocked) {
            if (!blocked.equals(blockedName)) {
                newBlocked[index] = blocked;
                index++;
            }
        }
        this.blocked = newBlocked;
    }

    public void addBlocked(String blockedName) {
        String[] newBlocked = new String[this.blocked.length + 1];
        System.arraycopy(this.blocked, 0, newBlocked, 0, this.blocked.length);
        newBlocked[this.blocked.length] = blockedName;
        this.blocked = newBlocked;
    }


    public boolean equals(Object o) {
        if (!(o instanceof User user)) {
            return false;
        }

        return user.getUsername().equals(this.getUsername()) && user.getPassword().equals(this.getPassword());
    }


    public void encodeImage(byte[] imageBytes) {
        this.image = Base64.getEncoder().encodeToString(imageBytes);
    }

    public byte[] decodeImage() { //to be used with GUI to display image with byte info
        return image != null ? Base64.getDecoder().decode(image) : null;
    }

    public boolean isBlocked(String blockedUsername) {
        if (blocked != null) {
            for (String s : blocked) {
                if (s.equals(blockedUsername)) {
                    return true;
                }
            }
        }
        return false;
    }
}