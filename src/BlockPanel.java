import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * BlockPanel
 * Displays blocked users list and allows you
 * to search and block users
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public class BlockPanel extends JPanel {
    private final MainFrame frame;
    private final JPanel panel = new JPanel();
    private final User current;
    private final String[] blocked;
    private final UserBar[] bars;
    private final JPanel menu = new JPanel();
    private final JButton back = new JButton("<-");
    private final JButton close = new JButton("X");
    private final JTextField searchBar = new JTextField("Add Friend");
    private final JButton searchButton = new JButton("Search");


    public BlockPanel(User user, MainFrame frame) {
        this.frame = frame;
        current = user;
        this.setLayout(new BorderLayout());
        blocked = current.getBlocked();
        bars = new UserBar[blocked.length];
        //Layout Configs
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        menu.setLayout(new BorderLayout());
        // ActionListening
        close.addActionListener(action);
        back.addActionListener(action);
        searchButton.addActionListener(action);
        searchBar.addActionListener(action);
        createBlocked();
        menu.add(close, BorderLayout.EAST);
        menu.add(back, BorderLayout.WEST);
        this.add(menu, BorderLayout.NORTH);
        this.add(panel);
        JPanel lowerPanel = new JPanel();
        lowerPanel.setLayout(new BoxLayout(lowerPanel, BoxLayout.X_AXIS));
        lowerPanel.add(searchBar);
        lowerPanel.add(searchButton);
        this.add(lowerPanel, BorderLayout.SOUTH);
    }

    private void createBlocked() {
        for (int i = 0; i < blocked.length; i++) {
            bars[i] = new UserBar(blocked[i], frame.getClient(), false);
            panel.add(bars[i]);
        }
    }

    ActionListener action = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            //Closes GUI
            if (e.getSource().equals(close)) {
                frame.exit();
            } else if (e.getSource().equals(back)) {
                backHandler();
            } else if (e.getSource().equals(searchButton)) {
                searchHandler(searchBar.getText());
            }
            panel.revalidate();
        }
    };

    private void searchHandler(String query) {
        User user = frame.getClient().getUser();
        new UserSearchFrame(frame.getClient(), frame.getClient().searchUser(query), user.getUsername(), user.getBlocked(), false);
    }

    private void backHandler() {
        frame.switchMenus(Menu.PROFILE, this, null);
    }
}
