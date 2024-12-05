import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

public class MainPanel extends JPanel implements ActionListener { // TODO: Profile button, Search bar, Messages
    private final JPanel menuBar = new JPanel(); // Top menu bar
    private final JPanel mainContentShell = new JPanel(); // Contains Search and mainContent
    private final JPanel mainContent = new JPanel(); // For messages

    private final MainFrame window;
    private final Client client;
    private User currentUser;

    private final JButton profileButton = new JButton("Profile");
    private final JButton xButton = new JButton("X");
    private final JTextField searchBar = new JTextField("Search Here:");

    private ArrayList<Message> receivedMessages;
    private ArrayList<MessageUserBar> bars = new ArrayList<>();

    public MainPanel(MainFrame window, Client client) {
        this.client = client;
        this.window = window;
        this.setLayout(new BorderLayout());
        this.currentUser = client.getUser();

        receivedMessages = client.getMessages()[1];
        initializeComponents();
    }

    private void initializeComponents() {
        Collections.reverse(receivedMessages);

        this.add(menuBar, BorderLayout.NORTH);
        this.add(mainContentShell, BorderLayout.CENTER);

        menuBar.setLayout(new BorderLayout());
        menuBar.add(profileButton, BorderLayout.WEST);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new FlowLayout());
        rightPanel.add(xButton);
        menuBar.add(rightPanel, BorderLayout.EAST);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new FlowLayout());
        centerPanel.add(new JLabel("Profile"));
        menuBar.add(centerPanel, BorderLayout.CENTER);


        mainContentShell.setLayout(new BorderLayout());
        mainContent.setLayout(new GridLayout(10,2));

        mainContentShell.add(mainContent, BorderLayout.CENTER);
        mainContentShell.add(searchBar, BorderLayout.NORTH);

        profileButton.addActionListener(this);
        searchBar.addActionListener(this);
        xButton.addActionListener(this);
        makeBars("");
    }

    public void makeBars(String query) { // makes list of messages
        this.currentUser = client.getUser();
        receivedMessages = client.getMessages()[1];
        for(MessageUserBar bar : bars) {
            mainContent.remove(bar);
        }
        bars = new ArrayList<>();
        HashMap<String, User> users = new HashMap<>();
        ArrayList<User> queriedUsers = client.searchUser(query);
        if (queriedUsers == null) {
            return;
        }

        for (Message m : receivedMessages) {
            User u = contains(queriedUsers, m.getSender());

            if (!users.containsKey(m.getSender()) && u != null) {
                if (Arrays.asList(currentUser.getBlocked()).contains(u.getUsername())) {
                    continue;
                }
                users.put(m.getSender(), u);
                boolean friend = contains(currentUser.getFriends(), m.getSender().trim()) != null;
                if (friend)
                    bars.addFirst(new MessageUserBar(currentUser, u, m.getMessage(), client, this, friend));
                else
                    bars.addLast(new MessageUserBar(currentUser, u, m.getMessage(), client, this, friend));
            }
        }
        for (MessageUserBar bar : bars) {
            mainContent.add(bar);
        }
    }

    private User contains(ArrayList<User> users, String user) {
        for (User u : users) {
            if (u.getUsername().equals(user) && !currentUser.getUsername().equals(user))
                return u;
        }
        return null;
    }

    private String contains(String[] users, String user) {
        for (String u : users) {
            if (u.trim().equals(user) && !currentUser.getUsername().trim().equals(user))
                return u;
        }
        return null;
    }

    public void removeBar(MessageUserBar bar) {
        mainContent.remove(bar);
        this.bars.remove(bar);
        this.repaint();
        this.revalidate();
    }

    public void switchMenu(Menu newMenu, String userToMessage) {
        SwingUtilities.invokeLater(() -> window.switchMenus(newMenu, this, userToMessage));
    }

    public void switchMenu(Menu newMenu) {
        if (newMenu.equals(Menu.MESSAGE)) {
            throw new RuntimeException("No User to Message");
        }
        switchMenu(newMenu, null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        this.currentUser = client.getUser();
        makeBars("");
        if (e.getSource().equals(searchBar)) {
            searchHandler(e);
        } else if (e.getSource().equals(profileButton)) {
            profileButtonHandler();
        } else if (e.getSource().equals(xButton)) {
            client.exit();
            window.dispose();
        }
        this.revalidate();
        this.repaint();
    }

    private void searchHandler(ActionEvent e) {
        JTextField s = (JTextField) e.getSource();
        makeBars(s.getText());
    }

    private void profileButtonHandler() {
        switchMenu(Menu.PROFILE);
    }

}