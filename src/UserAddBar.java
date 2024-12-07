import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class UserAddBar extends JPanel implements ActionListener {
    private final String user;
    private final JButton add = new JButton("+");
    private final UserSearchFrame frame;
    private final Client client;
    private final boolean friend;

    public UserAddBar(String user, UserSearchFrame frame, Client client, boolean friend) {
        this.user = user;
        this.frame = frame;
        this.client = client;
        this.friend = friend;
        this.setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        add.addActionListener(this);
        this.add(new JLabel(user));
        this.add(add);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        System.out.println("asdf");
        if (friend)
            client.updateFriend(user, true);
        else
            client.updateBlocked(user, true);

        frame.revalidate();
        frame.remove(this);
    }
}