import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

import static java.lang.Thread.sleep;
enum Menu {
    AUTH,
    MAIN,
    MESSAGE,
    PROFILE,
    FRIEND,
    BLOCKED
}


public class MainFrame extends JFrame {
    private final Client client = new Client();
    private MainPanel mainPanel;
    private ProfilePanel profilePanel;
    private FriendPanel friendPanel;
    private BlockPanel blockedPanel;
    private final AuthPanel authPanel = new AuthPanel(this, client);

    public MainFrame() {
        super("BoilerChat");
        this.setLayout(new BorderLayout());
        this.setSize(350, 250);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.add(authPanel, BorderLayout.CENTER);
        this.setVisible(true);
    }

    public void switchMenus(Menu menu, JPanel oldPanel) {
        if (menu.equals(Menu.MESSAGE))
            throw new RuntimeException("No User to Message");
        switchMenus(menu, oldPanel, null);
    }

    public void switchMenus(Menu menu, JPanel oldPanel, String userToMessage) { // Call this with an enum when switching to next menu
        switch (menu) {
            case AUTH -> {
                this.setSize(800, 800);
                System.out.println("Switched to Auth");
                switchHelper(oldPanel, authPanel);
            }
            case MAIN -> {
                this.setSize(800, 800);
                System.out.println("Switched to Main");
                if (mainPanel == null)
                    mainPanel = new MainPanel(this, client);
                switchHelper(oldPanel, mainPanel);
            }
            case MESSAGE -> {
                this.setSize(800, 800);
                System.out.println("Switched to Message | User is: " + userToMessage);
                ArrayList<User> containsUsername = client.searchUser(userToMessage); //gets all users with username that contains userToMessage string
                User recipient = null;
                for (User user : containsUsername) { //find exact match
                    if (user.getUsername().equals(userToMessage)) {
                        recipient = user;
                        break;
                    }
                }
                switchHelper(oldPanel, new MessagesPanel(client.getUser(), recipient, client, this)); //TODO: Replace with new MessagePanel()
            }
            case PROFILE -> {
                this.setSize(800, 800);
                if (profilePanel == null)
                    profilePanel = new ProfilePanel(client.getUser(), this);
                switchHelper(oldPanel, profilePanel);
            }
            case FRIEND -> {
                this.setSize(800, 800);
                if (friendPanel == null)
                    friendPanel = new FriendPanel(client.getUser(), this);
                switchHelper(oldPanel, friendPanel);
            }
            case BLOCKED -> {
                this.setSize(800, 800);
                if (blockedPanel == null)
                    blockedPanel = new BlockPanel(client.getUser(), this);
                switchHelper(oldPanel, blockedPanel);
            }
            default -> throw new RuntimeException("Invalid Enum");
        }
    }

    public void exit() {
        client.exit();
        System.exit(0);
    }

    private void switchHelper(JPanel oldPanel, JPanel newPanel) {
        this.remove(oldPanel);
        this.add(newPanel);
        this.revalidate();
        this.repaint();
    }

    public Client getClient() {
        return client;
    }

    public static void main(String[] args) {
        new MainFrame();
    }
}