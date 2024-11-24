import javax.smartcardio.Card;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import static java.lang.Thread.sleep;
enum Menu {
    LOGIN,
    REGISTER,
    MAIN,
    MESSAGE,
    PROFILE,
    // TODO: Add blocked and friends as needed
}


public class MainFrame extends JFrame {
    private final Client client = new Client();
    private final MainPanel mainPanel = new MainPanel(this, client);

    public MainFrame() {
        super("CS180 Team Project");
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
                switchHelper(oldPanel, mainPanel);
            }
            case MESSAGE -> {
                System.out.println("Switched to Message | User is: " + userToMessage);
                switchHelper(oldPanel, null); //TODO: Replace with new MessagePanel()
            }
            case PROFILE -> {
                System.out.println("Switched to Profile");
                switchHelper(oldPanel, null); //TODO: Replace with new ProfilePanel()
            }
            default -> throw new RuntimeException("Invalid Enum");
        }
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