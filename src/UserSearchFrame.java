import javax.swing.*;
import java.util.ArrayList;
import java.util.Arrays;

public class UserSearchFrame extends JFrame {
    private final ArrayList<User> users;
    private final String username;
    private final String[] bannedUsers;
    private final ArrayList<UserAddBar> bars = new ArrayList<>();
    private final JPanel panel = new JPanel();
    private final Client client;
    private final boolean friend;

    public UserSearchFrame(Client client, ArrayList<User> users, String username, String[] bannedUsers, boolean friend) {
        super("Users");
        this.setVisible(true);
        this.setSize(400, 800);

        this.friend = friend;
        this.client = client;
        this.bannedUsers = bannedUsers;
        this.users = users;
        this.username = username;
        for (User u : users) {
            if (Arrays.asList(bannedUsers).contains(username.strip())) {
                System.out.println(u.getUsername());
                continue;
            }
            if (u.getUsername().strip().equals(username.strip()))
                continue;
            UserAddBar bar = new UserAddBar(u.getUsername().strip(), this, client, friend);
            bars.add(bar);
            panel.add(bar);
        }
        this.add(panel);
    }

    public void remove(UserAddBar bar) {
        for (UserAddBar b : bars) {
            panel.remove(b);
//            if (b.equals(bar)) {
////                panel.remove(b);
//                this.bars.remove(bar);
//            }
        }
        bars.remove(bar);
        this.revalidate();
        this.repaint();
        for (UserAddBar b : bars) {
            panel.add(b);
        }
        this.revalidate();
        this.repaint();
    }
}