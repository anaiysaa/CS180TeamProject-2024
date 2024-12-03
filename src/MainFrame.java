import javax.swing.*;
import java.awt.*;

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
    private final AuthPanel authPanel = new AuthPanel(this, client);
    private FriendPanel friendFrame;
    private BlockPanel blockedFrame;

    public MainFrame() {
        super("BoilerChat");
        this.setSize(350, 250);
        this.setLayout(new BorderLayout());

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
                switchHelper(oldPanel, new MainPanel(this, client));
            }
            case MESSAGE -> {
                this.setSize(800, 800);
                System.out.println("Switched to Message | User is: " + userToMessage);
                switchHelper(oldPanel, null); //TODO: Replace with new MessagePanel()
            }
            case PROFILE -> {
                this.setSize(800, 800);
                switchHelper(oldPanel, new ProfilePanel(client.getUser(), this));
            }
            case FRIEND -> {
                this.setSize(800, 800);
                if (friendFrame == null)
                    friendFrame = new FriendPanel(client.getUser(), this);
                switchHelper(oldPanel, friendFrame);
            }
            case BLOCKED -> {
                this.setSize(800, 800);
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

    public static void main(String[] args) {
        new MainFrame();
    }
}