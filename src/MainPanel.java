import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

public class MainPanel extends JPanel implements ActionListener { // TODO: Profile button, Search bar, Messages
    private final MainFrame window;
    private final Client client;
    private final JButton profileButton = new JButton("Profile");
    private final JPanel menuBar = new JPanel(); // Top menu bar
    private final JPanel mainContentShell = new JPanel(); // Contains Search and mainContent
    private final JPanel mainContent = new JPanel(); // For messages
    private final JTextField searchBar = new JTextField("Search Here:");
    private final ArrayList<Message> sentMessages;
    private final ArrayList<Message> receivedMessages;
    private ArrayList<MessageUserBar> bars = new ArrayList<>();
    private ArrayList<JButton> lines = new ArrayList<>();
    private User currentUser;

    public MainPanel(MainFrame window, Client client) {
        this.client = client;
        this.window = window;

        this.setLayout(new BorderLayout());
        this.setBackground(Color.GREEN);

        client.login("JohnDoe", "123456");
        this.currentUser = client.getUser();
        sentMessages = client.getMessages()[0];
        receivedMessages = client.getMessages()[1];
        Collections.reverse(receivedMessages);

        this.add(menuBar, BorderLayout.NORTH);
        this.add(mainContentShell, BorderLayout.CENTER);
        menuBar.setLayout(new GridLayout(0, 10));
        menuBar.add(profileButton);
        profileButton.addActionListener(this);

        mainContentShell.setLayout(new BorderLayout());
        mainContent.setLayout(new GridLayout(10,2));
        mainContentShell.add(mainContent, BorderLayout.CENTER);
        mainContentShell.add(searchBar, BorderLayout.NORTH);
        searchBar.addActionListener(this);

        makeBars("");

    }

    private void makeBars(String query) { // makes list of messages
        for(JButton line : lines) {
            mainContent.remove(line);
        }
        bars = new ArrayList<>();
        lines = new ArrayList<>();
        HashMap<String, User> users = new HashMap<>();
        ArrayList<User> queriedUsers = client.searchUser(query);
        if (queriedUsers == null)
            return;

        for (Message m : receivedMessages) {
            User u = contains(queriedUsers, m.getSender());

            if (!users.containsKey(m.getSender()) && u != null) {
                users.put(m.getSender(), u);
                bars.add(new MessageUserBar(u, m.getMessage()));
            }
        }
        for (MessageUserBar bar : bars) {
            lines.add(new JButton(bar.getUser().getUsername() + " : " + bar.getMessage()));
            mainContent.add(lines.getLast());
        }
    }

    private User contains(ArrayList<User> users, String user) {
        for (User u : users) {
            if (u.getUsername().equals(user) && !currentUser.getUsername().equals(user))
                return u;
        }
        return null;
    }



    public void switchMenu(Menu newMenu) {
        SwingUtilities.invokeLater(() -> window.switchMenus(newMenu, this));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource().equals(searchBar)) {
            JTextField s = (JTextField) e.getSource();
            makeBars(s.getText());
            System.out.println(s.getText());
        } else if (e.getSource().equals(profileButton)) {
            System.out.println("Profile");
        }
        this.revalidate();
        this.repaint();
    }
}