package billetera;

import javax.swing.*;

public class NotificadorSwing implements INotificadorEmail {

    private final JTextArea output;

    public NotificadorSwing(JTextArea output) {
        this.output = output;
    }

    @Override
    public void enviarNotificacion(String mensaje, String email) {
        output.append("[Email a " + email + "] " + mensaje + "\n");
    }
}
