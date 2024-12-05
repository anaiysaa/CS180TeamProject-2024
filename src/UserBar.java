import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
// Bar for Friend and Blocked menus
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