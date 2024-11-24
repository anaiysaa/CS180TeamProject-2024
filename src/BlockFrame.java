import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BlockFrame {
    private JFrame blockFrame = new JFrame("block List");
    private JPanel panel = new JPanel();
    private User current;
    private String[] blocks;
    private int blockCount;
    private JPanel menu = new JPanel();
    private JPanel optionPanel = new JPanel();
    private JButton back = new JButton("<-");
    private JButton close = new JButton("X");
    private JButton remove = new JButton("Unblock User");
    private JTextField removeField = new JTextField();
    protected JButton unblock = new JButton("Unblock");
    int count;


    public BlockFrame(User user) {
        current = user;
        blockFrame.setLayout(new BorderLayout());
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
        blockFrame.add(menu, BorderLayout.NORTH);
        blockFrame.add(panel);
        blockFrame.setSize(480, 620);

        blockFrame.setLocationRelativeTo(null);
        blockFrame.setVisible(true);


    }

    ActionListener action = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == close) {
                blockFrame.dispose();
            }
            if (e.getSource() == back) {
                blockFrame.dispose();
                new ProfileFrame(current);
            }
            if (e.getSource() == remove) {
                removeField.setColumns(10);
                optionPanel.add(unblock, BorderLayout.WEST);
                optionPanel.add(removeField, BorderLayout.NORTH);
                unblock.addActionListener(action);
                blockFrame.add(optionPanel, BorderLayout.SOUTH);

                panel.revalidate();
            }
            if (e.getSource() == unblock) {
                removeblock(removeField.getText());
                blockFrame.dispose();
                new BlockFrame(current);


            }



        }
    };

    // Creates blocked user
    private void createBlock(String user) {
        JLabel blockInput = new JLabel(user);
        JPanel blockPanel = new JPanel();
        blockInput.setAlignmentX(Component.CENTER_ALIGNMENT);
        blockPanel.add(blockInput);
        panel.add(blockPanel);


    }
    //Remove Blocked user
    private void removeblock(String blockName) {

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
                newBlockArray[i] = blocks[i+1];
                n = 1;
                continue;
            }
            newBlockArray[i] = blocks[i + n];
        }
        current.setBlocked(newBlockArray);


    }
}
