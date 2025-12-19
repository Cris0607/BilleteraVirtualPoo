package billetera;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BilleteraUI extends JFrame {

    private final JTextArea output = new JTextArea();
    private final RepositorioDAT repo;
    private final BilleteraService service;

    public BilleteraUI() {
        setTitle("Billetera Virtual - Interfaz");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);

        output.setEditable(false);

        // Repo DAT (persistente)
        repo = new RepositorioDAT("billetera.dat");
        INotificadorEmail notificador = new NotificadorSwing(output);
        service = new BilleteraService(repo, notificador);

        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new GridLayout(0, 1, 8, 8));
        panelBotones.setPreferredSize(new Dimension(250, 0));

        panelBotones.add(crearBoton("Registrar Usuario", e -> abrirMenuUsuarios()));
        panelBotones.add(crearBoton("Registrar Servicio", e -> abrirRegistrarServicio()));
        panelBotones.add(crearBoton("Registrar Transacciones", e -> abrirMenuTransacciones()));
        panelBotones.add(crearBoton("Consultar Información", e -> abrirConsultas()));
        panelBotones.add(crearBoton("Salir", e -> System.exit(0)));

        JScrollPane scroll = new JScrollPane(output);

        add(panelBotones, BorderLayout.WEST);
        add(scroll, BorderLayout.CENTER);
    }

    private JButton crearBoton(String texto, java.awt.event.ActionListener action) {
        JButton b = new JButton(texto);
        b.addActionListener(action);
        return b;
    }

    // ===== Menús =====

    private void abrirMenuUsuarios() {
        JDialog dialog = new JDialog(this, "Usuarios", true);
        dialog.setSize(300, 250);
        dialog.setLayout(new GridLayout(0, 1, 5, 5));

        dialog.add(crearBoton("Registrar Usuario", e -> {
            dialog.dispose();
            abrirRegistrarUsuario();
        }));

        dialog.add(crearBoton("Dar de baja usuario", e -> {
            dialog.dispose();
            abrirDarBajaUsuario();
        }));

        dialog.add(crearBoton("Activar usuario", e -> {
            dialog.dispose();
            abrirActivarUsuario();
        }));

        dialog.add(crearBoton("Volver", e -> dialog.dispose()));

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void abrirMenuTransacciones() {
        JDialog dialog = new JDialog(this, "Registrar Transacciones", true);
        dialog.setSize(300, 300);
        dialog.setLayout(new GridLayout(0, 1, 5, 5));

        dialog.add(crearBoton("Recargar Saldo", e -> {
            dialog.dispose();
            abrirRecarga();
        }));

        dialog.add(crearBoton("Retirar Saldo", e -> {
            dialog.dispose();
            abrirRetiro();
        }));

        dialog.add(crearBoton("Transferir", e -> {
            dialog.dispose();
            abrirTransferencia();
        }));

        dialog.add(crearBoton("Pagar Servicio", e -> {
            dialog.dispose();
            abrirPagarServicio();
        }));

        dialog.add(crearBoton("Volver", e -> dialog.dispose()));

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void abrirConsultas() {
        JDialog dialog = new JDialog(this, "Consultas", true);
        dialog.setSize(350, 300);
        dialog.setLayout(new GridLayout(0, 1, 8, 8));

        dialog.add(crearBoton("Usuarios", e -> {
            output.setText("");
            output.append("=== Usuarios ===\n");
            for (Usuario u : service.listarUsuarios()) {
                double saldo = u.getBilletera().getSaldo();
                output.append(String.format("%s - %s @%s | saldo=%.2f | activo=%s%n",
                        u.getId(), u.getNombre(), u.getAlias(), saldo, u.isActivo()));
            }
        }));

        dialog.add(crearBoton("Servicios", e -> {
            output.setText("");
            output.append("=== Servicios ===\n");
            for (Servicio s : service.listarServicios()) {
                output.append(s.getIdServicio() + " - " + s.getNombre() + "\n");
            }
        }));

        dialog.add(crearBoton("Movimientos", e -> {
            output.setText("");
            output.append("=== Movimientos ===\n");
            for (Usuario u : service.listarUsuarios()) {
                output.append("Usuario @" + u.getAlias() + ":\n");
                for (Transaccion t : u.getBilletera().getHistorial()) {
                    output.append("- " + t + "\n");
                }
            }
        }));

        dialog.add(crearBoton("Volver", e -> dialog.dispose()));

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ===== Usuarios =====

    private void abrirRegistrarUsuario() {
        JDialog dialog = new JDialog(this, "Registrar Usuario", true);
        dialog.setSize(450, 280);
        dialog.setLayout(new GridLayout(0, 2, 5, 5));

        JTextField nombre = new JTextField();
        JTextField alias = new JTextField();
        JTextField email = new JTextField();

        dialog.add(new JLabel("Nombre:"));
        dialog.add(nombre);

        dialog.add(new JLabel("Alias (único):"));
        dialog.add(alias);

        dialog.add(new JLabel("Email:"));
        dialog.add(email);

        JButton btnRegistrar = new JButton("Registrar");
        JButton btnVolver = new JButton("Volver");

        btnRegistrar.addActionListener(e -> {
            try {
                String n = nombre.getText().trim();
                String a = alias.getText().trim();
                String em = email.getText().trim();

                if (n.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "El nombre no puede estar vacío.");
                    return;
                }
                if (!n.matches(".*[a-zA-ZáéíóúÁÉÍÓÚñÑ].*")) {
                    JOptionPane.showMessageDialog(dialog, "El nombre debe contener al menos una letra.");
                    return;
                }
                if (a.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "El alias no puede estar vacío.");
                    return;
                }
                if (a.contains(" ")) {
                    JOptionPane.showMessageDialog(dialog, "El alias no debe contener espacios.");
                    return;
                }
                if (!validarEmail(em)) {
                    JOptionPane.showMessageDialog(dialog, "El correo electrónico no es válido.");
                    return;
                }

                service.registrarUsuario(n, a, em);

                output.setText("");
                output.append("Usuario registrado: @" + a + "\n");
                dialog.dispose();

            } catch (AliasDuplicadoException ex) {
                JOptionPane.showMessageDialog(dialog, "El alias ya está en uso.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ocurrió un error al registrar el usuario.");
            }
        });

        btnVolver.addActionListener(e -> dialog.dispose());

        dialog.add(btnRegistrar);
        dialog.add(btnVolver);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void abrirDarBajaUsuario() {
        JDialog dialog = new JDialog(this, "Dar de baja usuario", true);
        dialog.setSize(350, 200);
        dialog.setLayout(new GridLayout(0, 2, 5, 5));

        JTextField alias = new JTextField();

        dialog.add(new JLabel("Alias:"));
        dialog.add(alias);

        JButton btnOk = new JButton("Dar de baja");
        JButton btnVolver = new JButton("Volver");

        btnOk.addActionListener(e -> {
            try {
                String a = alias.getText().trim();
                service.darDeBajaUsuario(a);
                output.setText("");
                output.append("Usuario @" + a + " ha sido dado de baja.\n");
                dialog.dispose();
            } catch (UsuarioNoEncontradoException ex) {
                JOptionPane.showMessageDialog(dialog, "Usuario no encontrado.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ocurrió un error.");
            }
        });

        btnVolver.addActionListener(e -> dialog.dispose());

        dialog.add(btnOk);
        dialog.add(btnVolver);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void abrirActivarUsuario() {
        JDialog dialog = new JDialog(this, "Activar usuario", true);
        dialog.setSize(350, 200);
        dialog.setLayout(new GridLayout(0, 2, 5, 5));

        JTextField alias = new JTextField();

        dialog.add(new JLabel("Alias:"));
        dialog.add(alias);

        JButton btnOk = new JButton("Activar");
        JButton btnVolver = new JButton("Volver");

        btnOk.addActionListener(e -> {
            try {
                String a = alias.getText().trim();
                service.activarUsuario(a);
                output.setText("");
                output.append("Usuario @" + a + " ha sido activado.\n");
                dialog.dispose();
            } catch (UsuarioNoEncontradoException ex) {
                JOptionPane.showMessageDialog(dialog, "Usuario no encontrado.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ocurrió un error.");
            }
        });

        btnVolver.addActionListener(e -> dialog.dispose());

        dialog.add(btnOk);
        dialog.add(btnVolver);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ===== Servicios =====

    private void abrirRegistrarServicio() {
        JDialog dialog = new JDialog(this, "Registrar Servicio", true);
        dialog.setSize(450, 240);
        dialog.setLayout(new GridLayout(0, 2, 5, 5));

        JTextField nombre = new JTextField();
        JTextField costoBase = new JTextField();

        dialog.add(new JLabel("Nombre del servicio:"));
        dialog.add(nombre);

        dialog.add(new JLabel("Costo base (mayor a 0):"));
        dialog.add(costoBase);

        JButton btnRegistrar = new JButton("Registrar");
        JButton btnVolver = new JButton("Volver");

        btnRegistrar.addActionListener(e -> {
            try {
                String n = nombre.getText().trim();
                if (n.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "El nombre del servicio no puede estar vacío.");
                    return;
                }
                if (service.existeServicioConNombre(n)) {
                    JOptionPane.showMessageDialog(dialog, "Ya existe un servicio con ese nombre.");
                    return;
                }

                double c = Double.parseDouble(costoBase.getText().trim());
                if (c <= 0) {
                    JOptionPane.showMessageDialog(dialog, "El costo base debe ser mayor que cero.");
                    return;
                }

                service.registrarServicio(n, c);

                output.setText("");
                output.append("Servicio registrado: " + n + "\n");
                dialog.dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "El costo base debe ser un número válido.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ocurrió un error al registrar el servicio.");
            }
        });

        btnVolver.addActionListener(e -> dialog.dispose());

        dialog.add(btnRegistrar);
        dialog.add(btnVolver);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ===== Transacciones =====

    private void abrirRecarga() {
        JDialog dialog = new JDialog(this, "Recargar Saldo", true);
        dialog.setSize(450, 240);
        dialog.setLayout(new GridLayout(0, 2, 5, 5));

        JTextField alias = new JTextField();
        JTextField monto = new JTextField();

        dialog.add(new JLabel("Alias:"));
        dialog.add(alias);

        dialog.add(new JLabel("Monto:"));
        dialog.add(monto);

        JButton btnOk = new JButton("Recargar");
        JButton btnVolver = new JButton("Volver");

        btnOk.addActionListener(e -> {
            try {
                double m = Double.parseDouble(monto.getText().trim());
                output.setText("");
                service.recargar(alias.getText().trim(), m);
                output.append("Recarga realizada.\n");
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "El monto debe ser un número válido.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });

        btnVolver.addActionListener(e -> dialog.dispose());

        dialog.add(btnOk);
        dialog.add(btnVolver);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void abrirRetiro() {
        JDialog dialog = new JDialog(this, "Retirar Saldo", true);
        dialog.setSize(450, 240);
        dialog.setLayout(new GridLayout(0, 2, 5, 5));

        JTextField alias = new JTextField();
        JTextField monto = new JTextField();

        dialog.add(new JLabel("Alias:"));
        dialog.add(alias);

        dialog.add(new JLabel("Monto:"));
        dialog.add(monto);

        JButton btnOk = new JButton("Retirar");
        JButton btnVolver = new JButton("Volver");

        btnOk.addActionListener(e -> {
            try {
                double m = Double.parseDouble(monto.getText().trim());
                output.setText("");
                service.retirar(alias.getText().trim(), m);
                output.append("Retiro realizado.\n");
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "El monto debe ser un número válido.");
            } catch (SaldoInsuficienteException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ocurrió un error al realizar el retiro.");
            }
        });

        btnVolver.addActionListener(e -> dialog.dispose());

        dialog.add(btnOk);
        dialog.add(btnVolver);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void abrirTransferencia() {
        JDialog dialog = new JDialog(this, "Transferir", true);
        dialog.setSize(450, 280);
        dialog.setLayout(new GridLayout(0, 2, 5, 5));

        JTextField origen = new JTextField();
        JTextField destino = new JTextField();
        JTextField monto = new JTextField();

        dialog.add(new JLabel("Alias Origen:"));
        dialog.add(origen);

        dialog.add(new JLabel("Alias Destino:"));
        dialog.add(destino);

        dialog.add(new JLabel("Monto:"));
        dialog.add(monto);

        JButton btnOk = new JButton("Transferir");
        JButton btnVolver = new JButton("Volver");

        btnOk.addActionListener(e -> {
            try {
                double m = Double.parseDouble(monto.getText().trim());
                output.setText("");
                service.transferir(origen.getText().trim(), destino.getText().trim(), m);
                output.append("Transferencia realizada.\n");
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "El monto debe ser un número válido.");
            } catch (SaldoInsuficienteException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });

        btnVolver.addActionListener(e -> dialog.dispose());

        dialog.add(btnOk);
        dialog.add(btnVolver);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void abrirPagarServicio() {
        List<Servicio> servicios = service.listarServicios();
        if (servicios.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay servicios registrados. Registre servicios primero.");
            return;
        }

        JDialog dialog = new JDialog(this, "Pagar Servicio", true);
        dialog.setSize(450, 240);
        dialog.setLayout(new GridLayout(0, 2, 5, 5));

        JTextField alias = new JTextField();
        JComboBox<Servicio> comboServicios = new JComboBox<>(servicios.toArray(new Servicio[0]));

        dialog.add(new JLabel("Alias:"));
        dialog.add(alias);

        dialog.add(new JLabel("Servicio:"));
        dialog.add(comboServicios);

        JButton btnOk = new JButton("Pagar");
        JButton btnVolver = new JButton("Volver");

        btnOk.addActionListener(e -> {
            try {
                String a = alias.getText().trim();
                Servicio s = (Servicio) comboServicios.getSelectedItem();
                if (s == null) {
                    JOptionPane.showMessageDialog(dialog, "Seleccione un servicio.");
                    return;
                }

                double monto = s.calcularMontoPagar();

                int opt = JOptionPane.showConfirmDialog(
                        dialog,
                        "Total a pagar por " + s.getNombre() + ": $" + monto + "\n¿Desea confirmar el pago?",
                        "Confirmar pago",
                        JOptionPane.YES_NO_OPTION
                );

                if (opt != JOptionPane.YES_OPTION) return;

                output.setText("");
                service.pagarServicio(a, s.getIdServicio());
                output.append("Pago de servicio realizado.\n");
                dialog.dispose();

            } catch (SaldoInsuficienteException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });

        btnVolver.addActionListener(e -> dialog.dispose());

        dialog.add(btnOk);
        dialog.add(btnVolver);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ===== Util =====

    private boolean validarEmail(String email) {
        if (email == null) return false;
        email = email.trim();
        int at = email.indexOf('@');
        int dot = email.lastIndexOf('.');
        return at > 0 && dot > at + 1 && dot < email.length() - 1;
    }
}
