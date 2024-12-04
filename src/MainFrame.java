import javax.swing.*;
import java.awt.*;

import static java.lang.Thread.sleep;
enum Menu {
    LOGIN,
    REGISTER,
    MAIN,
    MESSAGE,
    PROFILE,
    FRIEND,
    BLOCKED
}


public class MainFrame extends JFrame {
    private final Client client = new Client();
    private final MainPanel mainPanel = new MainPanel(this, client);
    private final ProfilePanel profileFrame = new ProfilePanel(client.getUser(), this);
    private FriendPanel friendFrame;
    private BlockPanel blockedFrame;

    public MainFrame() {
        super("BoilerChat");
        this.setSize(800, 800);
        this.setLayout(new BorderLayout());

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.add(new MainPanel(this, client), BorderLayout.CENTER);
        this.setVisible(true);

    }

    public void switchMenus(Menu menu, JPanel oldPanel) {
        if (menu.equals(Menu.MESSAGE))
            throw new RuntimeException("No User to Message");
        switchMenus(menu, oldPanel, null);
    }

    public void switchMenus(Menu menu, JPanel oldPanel, String userToMessage) { // Call this with an enum when switching to next menu
        switch (menu) {
            case LOGIN -> {
                System.out.println("Switched to Login");
                switchHelper(oldPanel, null); //TODO: Replace with new LoginPanel()
            }
            case REGISTER -> {
                System.out.println("Switched to Register");
                switchHelper(oldPanel, null); //TODO: Replace with new RegisterPanel()
            }
            case MAIN -> {
                System.out.println("Switched to Main");
                mainPanel.makeBars("");
                switchHelper(oldPanel, mainPanel);
            }
            case MESSAGE -> {
                System.out.println("Switched to Message | User is: " + userToMessage);
                switchHelper(oldPanel, null); //TODO: Replace with new MessagePanel()
            }
            case PROFILE -> {
                switchHelper(oldPanel, profileFrame);
            }
            case FRIEND -> {
                if (friendFrame == null)
                    friendFrame = new FriendPanel(client.getUser(), this);
                switchHelper(oldPanel, friendFrame);
            }
            case BLOCKED -> {
                if (blockedFrame == null)
                    blockedFrame = new BlockPanel(client.getUser(), this);
                switchHelper(oldPanel, blockedFrame);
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