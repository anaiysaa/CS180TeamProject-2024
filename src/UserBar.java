import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * UserBar
 * Displays user information for friend and block panels
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public class UserBar extends JPanel implements ActionListener {
    private final JLabel name;
    private final JButton removeUser = new JButton("-");
    private final Client client;
    private final boolean friend;

    public UserBar(String name, Client client, boolean friend) {
        this.name = new JLabel(name);
        this.client = client;
        this.friend = friend;

        this.removeUser.addActionListener(this);
        removeUser.setBackground(new Color(0x040F1B));
        removeUser.setOpaque(true);
        removeUser.setBorderPainted(false);
        removeUser.setForeground(Color.white);
        this.setBackground(new Color(0xFAF2DF));


        this.add(this.name);
        this.add(this.removeUser);

    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource().equals(removeUser)) {
            System.out.println(name.getText());
            if (this.friend)
                client.updateFriend(name.getText().trim(), false);
            else
                client.updateBlocked(name.getText().trim(), false);
            this.hide();
        }
    }
}