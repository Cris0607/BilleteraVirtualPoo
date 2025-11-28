package billetera;

import java.util.*;

public class BilleteraService {

    private final IRepositorioUsuario repositorio;
    private final INotificadorEmail notificador;

    private final Map<String, Servicio> servicios = new HashMap<>();
    private int ultimoIdServicio = 0;

    public BilleteraService(IRepositorioUsuario repo, INotificadorEmail notificador) {
        this.repositorio = repo;
        this.notificador = notificador;
    }

    // ======= SERVICIOS =======

    public String generarNuevoIdServicio() {
        ultimoIdServicio++;
        return String.valueOf(ultimoIdServicio);
    }

    public void registrarServicio(Servicio s) {
        servicios.put(s.getIdServicio(), s);
    }

    public Servicio buscarServicio(String id) {
        Servicio s = servicios.get(id);
        if (s == null) throw new IllegalArgumentException("Servicio no encontrado: " + id);
        return s;
    }

    public Collection<Servicio> listarServicios() {
        return servicios.values();
    }

    // ======= USUARIOS / ESTADO =======

    public List<Usuario> listarUsuarios() {
        return repositorio.listarUsuarios();
    }

    public void darDeBajaUsuario(String alias) throws UsuarioNoEncontradoException {
        Usuario u = repositorio.buscarPorAlias(alias);
        u.setActivo(false);
    }

    public void activarUsuario(String alias) throws UsuarioNoEncontradoException {
        Usuario u = repositorio.buscarPorAlias(alias);
        u.setActivo(true);
    }

    // ======= OPERACIONES DE DINERO =======

    public void recargar(String alias, double monto) throws UsuarioNoEncontradoException {
        if (monto <= 0) throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        Usuario u = repositorio.buscarPorAlias(alias);
        if (!u.isActivo()) throw new RuntimeException("El usuario está inactivo.");

        u.getBilletera().recargar(monto);
        u.getBilletera().registrarTransaccion("Recarga", monto);
        notificador.enviarNotificacion("Recarga de $" + monto, u.getEmail());
    }

    public void retirar(String alias, double monto) throws UsuarioNoEncontradoException {
        if (monto <= 0) throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        Usuario u = repositorio.buscarPorAlias(alias);

        if (u.getBilletera().getSaldo() < monto) {
            throw new SaldoInsuficienteException("Saldo insuficiente para el retiro.");
        }

        u.getBilletera().retirar(monto);
        u.getBilletera().registrarTransaccion("Retiro", monto);
        notificador.enviarNotificacion("Retiro de $" + monto, u.getEmail());
    }

    public void transferir(String origen, String destino, double monto)
            throws UsuarioNoEncontradoException {

        if (monto <= 0) throw new IllegalArgumentException("El monto debe ser mayor que cero.");

        Usuario o = repositorio.buscarPorAlias(origen);
        Usuario d = repositorio.buscarPorAlias(destino);

        if (!o.isActivo() || !d.isActivo()) {
            throw new RuntimeException("Alguno de los usuarios está inactivo.");
        }

        if (o.getBilletera().getSaldo() < monto) {
            throw new SaldoInsuficienteException("Saldo insuficiente para la transferencia.");
        }

        o.getBilletera().retirar(monto);
        d.getBilletera().recargar(monto);

        o.getBilletera().registrarTransaccion(
                "Transferencia enviada a @" + destino, monto);

        d.getBilletera().registrarTransaccion(
                "Transferencia recibida de @" + origen, monto);

        notificador.enviarNotificacion(
                "Enviaste $" + monto + " a @" + destino, o.getEmail());
        notificador.enviarNotificacion(
                "Recibiste $" + monto + " de @" + origen, d.getEmail());
    }

    public void pagarServicio(String alias, String idServicio)
            throws UsuarioNoEncontradoException {

        Usuario u = repositorio.buscarPorAlias(alias);
        if (!u.isActivo()) throw new RuntimeException("El usuario está inactivo.");

        Servicio s = buscarServicio(idServicio);
        double monto = s.calcularMontoPagar(); // costo fijo

        if (u.getBilletera().getSaldo() < monto) {
            throw new SaldoInsuficienteException("Saldo insuficiente para pagar el servicio.");
        }

        u.getBilletera().retirar(monto);
        u.getBilletera().registrarTransaccion(
                "Pago del servicio " + s.getNombre(), monto);

        notificador.enviarNotificacion(
                "Pago del servicio " + s.getNombre() + " por $" + monto,
                u.getEmail()
        );
    }

    public boolean existeServicioConNombre(String nombre) {
        for (Servicio s : servicios.values()) {
            if (s.getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

}
