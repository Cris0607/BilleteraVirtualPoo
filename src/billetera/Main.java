package billetera;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new BilleteraUI().setVisible(true);
        });
    }
}
