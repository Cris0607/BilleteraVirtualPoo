package billetera;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BilleteraUI ui = new BilleteraUI();
            ui.setVisible(true);
        });
    }
}
