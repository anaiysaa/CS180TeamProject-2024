import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/**
 * FriendPanel
 * Displays friend list and allows users to
 * search and friend users
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public class FriendPanel extends JPanel {
    private final MainFrame frame;
    private final JPanel panel = new JPanel();
    private final User current;
    private String[] friends;
    private final UserBar[] bars;
    private final JPanel menu = new JPanel();
    private final JButton back = new JButton("←");
    private final JButton close = new JButton("X");
    private final JLabel title = new JLabel("Friends");


    public FriendPanel(User user, MainFrame frame) {
        this.frame = frame;
        current = user;
        this.setLayout(new BorderLayout());
        friends = current.getFriends();
        bars = new UserBar[friends.length];
        //friends[]
        //Layout Configs
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        menu.setLayout(new BorderLayout());
        // ActionListening
        close.addActionListener(action);
        back.addActionListener(action);
        createFriends();
        menu.add(title, BorderLayout.CENTER);
        menu.add(close, BorderLayout.EAST);
        menu.add(back, BorderLayout.WEST);


        JPanel lowerPanel = new JPanel();
        lowerPanel.setLayout(new BoxLayout(lowerPanel, BoxLayout.X_AXIS));
        this.add(lowerPanel, BorderLayout.SOUTH);
        //Colors
        menu.setBackground(new Color(0x040F1B));
        this.setBackground(new Color(0xFAF2DF));
        lowerPanel.setBackground(new Color(0xFAF2DF));
        panel.setBackground(new Color(0xFAF2DF));
        close.setBackground(new Color(0x040F1B));
        close.setForeground(Color.white);
        close.setOpaque(true);
        close.setBorderPainted(false);

        title.setForeground(Color.white);



        // Back Button
        back.setFont(new Font("Arial", Font.BOLD, 40));
        back.setMargin(new Insets(0, 0, 0, 0));
        back.setForeground(Color.WHITE);
        back.setBackground(Color.WHITE);
        back.setOpaque(false);
        back.setBorder(BorderFactory.createEmptyBorder());
        back.setPreferredSize(new Dimension(70, 30));

        this.add(menu, BorderLayout.NORTH);
        this.add(panel);


    }

    private void createFriends() {
        for (int i = 0; i < friends.length; i++) {
            bars[i] = new UserBar(friends[i], frame.getClient(), true);
//            if (i < 10)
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
            }
            panel.revalidate();
        }
    };

    private void handler() {
        this.friends = this.frame.getClient().getUser().getFriends();
    }

    private void backHandler() {
        frame.switchMenus(Menu.PROFILE, this, null);
    }
}
