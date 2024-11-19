import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class MainPanel extends JPanel {
    private final MainFrame window;

    public MainPanel(MainFrame window) {
        this.window = window;
        this.setLayout(new BorderLayout());
        this.setBackground(Color.GREEN);
    }

    public void switchMenu(Menu newMenu) {
        SwingUtilities.invokeLater(() -> window.switchMenus(newMenu, this));
    }
}