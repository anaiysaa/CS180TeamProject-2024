import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BlockPanel extends JPanel {
    private final MainFrame frame;
    private final JPanel panel = new JPanel();
    private final User current;
    private final String[] blocked;
    private UserBar[] bars;
    private final JPanel menu = new JPanel();
    private final JPanel optionPanel = new JPanel();
    private final JButton back = new JButton("<-");
    private final JButton close = new JButton("X");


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
        createBlocked();
        menu.add(close, BorderLayout.EAST);
        menu.add(back, BorderLayout.WEST);
        this.add(menu, BorderLayout.NORTH);
        this.add(panel);
    }

    private void createBlocked() {
        for (int i = 0; i < blocked.length; i++) {
            bars[i] = new UserBar(blocked[i], frame.getClient(), false);
//            if (i < 10)
            panel.add(bars[i]);
        }
    }

    ActionListener action = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            //Closes GUI
            if (e.getSource() == close) {
                frame.exit();
            }
            if (e.getSource() == back) {
                backHandler();
            }
            panel.revalidate();
        }
    };

    private void backHandler() {
        frame.switchMenus(Menu.PROFILE, this, null);
    }
}
