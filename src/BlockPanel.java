import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BlockPanel extends JPanel {
    private final MainFrame frame;
    private final JPanel panel = new JPanel();
    private final User current;
    private final String[] blocks;
    private int blockCount;
    private final JPanel menu = new JPanel();
    private final JPanel optionPanel = new JPanel();
    private final JButton back = new JButton("<-");
    private final JButton close = new JButton("X");
    private final JButton remove = new JButton("Unblock User");
    private final JTextField removeField = new JTextField();
    protected JButton unblock = new JButton("Unblock");


    public BlockPanel(User user, MainFrame frame) {
        this.frame = frame;
        current = user;
        this.setLayout(new BorderLayout());
        blockCount = current.getBlocked().length;
        blocks = current.getBlocked();
        //blocks[] *This is exact same logic as FriendFrame*
        for (int i = 0; i < blockCount; i++) {
            createBlock(blocks[i]);
        }
        //Layout Configs
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        menu.setLayout(new BorderLayout());
        // Actions
        close.addActionListener(action);
        back.addActionListener(action);
        remove.addActionListener(action);

        menu.add(remove, BorderLayout.CENTER);
        menu.add(close, BorderLayout.EAST);
        menu.add(back, BorderLayout.WEST);
        this.add(menu, BorderLayout.NORTH);
        this.add(panel);
    }

    ActionListener action = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == close) {
                frame.exit();
            }
            if (e.getSource() == back) {
                backHandler();
            }
            if (e.getSource() == remove) {
                removeHandler();
            }
            if (e.getSource() == unblock) {
                unblockHandler();
            }
        }
    };

    private void backHandler() {
        frame.switchMenus(Menu.PROFILE, this, null);
    }

    private void removeHandler() {
        removeField.setColumns(10);
        optionPanel.add(unblock, BorderLayout.WEST);
        optionPanel.add(removeField, BorderLayout.NORTH);
        unblock.addActionListener(action);
        this.add(optionPanel, BorderLayout.SOUTH);
    }

    private void unblockHandler() {
        removeBlock(removeField.getText());
        this.revalidate();
    }

    // Creates blocked user
    private void createBlock(String user) {
        JLabel blockInput = new JLabel(user);
        JPanel blockPanel = new JPanel();
        blockInput.setAlignmentX(Component.CENTER_ALIGNMENT);
        blockPanel.add(blockInput);
        panel.add(blockPanel);


    }

    //Remove Blocked user
    private void removeBlock(String blockName) {

        String[] newBlockArray = new String[0];
        int count = 0;
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i].equals(blockName)) {
                newBlockArray = new String[blockCount - 1];

                blockCount--;
                count++;

            }
        }
        if (count == 0) {
            return;
        }
        int n = 0;
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i].equals(blockName)) {
                newBlockArray[i] = blocks[i + 1];
                n = 1;
                continue;
            }
            newBlockArray[i] = blocks[i + n];
        }
        current.setBlocked(newBlockArray);


    }
}
