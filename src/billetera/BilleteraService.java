package billetera;

import java.util.List;

public class BilleteraService {

    private final IRepositorioUsuario repositorio;
    private final INotificadorEmail notificador;

    public BilleteraService(IRepositorioUsuario repositorio, INotificadorEmail notificador) {
        this.repositorio = repositorio;
        this.notificador = notificador;
    }

    // ===== Usuarios =====

    public List<Usuario> listarUsuarios() {
        return repositorio.listarUsuarios();
    }

    public void registrarUsuario(String nombre, String alias, String email)
            throws AliasDuplicadoException {

        String id = repositorio.generarNuevoIdUsuario();
        Usuario u = new Usuario(id, nombre, alias, email, true);
        repositorio.agregarUsuario(u);
        repositorio.guardar();
    }

    public void darDeBajaUsuario(String alias) throws UsuarioNoEncontradoException {
        Usuario u = repositorio.buscarPorAlias(alias);
        u.setActivo(false);
        repositorio.guardar();
    }

    public void activarUsuario(String alias) throws UsuarioNoEncontradoException {
        Usuario u = repositorio.buscarPorAlias(alias);
        u.setActivo(true);
        repositorio.guardar();
    }

    // ===== Servicios =====

    public List<Servicio> listarServicios() {
        return repositorio.listarServicios();
    }

    public boolean existeServicioConNombre(String nombre) {
        return repositorio.existeServicioConNombre(nombre);
    }

    public void registrarServicio(String nombre, double costoBase) {
        String id = repositorio.generarNuevoIdServicio();
        ServicioGenerico s = new ServicioGenerico(id, nombre, costoBase);
        repositorio.agregarServicio(s);
        repositorio.guardar();
    }

    // ===== Operaciones =====

    public void recargar(String alias, double monto) throws UsuarioNoEncontradoException {
        if (monto <= 0) throw new IllegalArgumentException("El monto debe ser mayor que cero.");

        Usuario u = repositorio.buscarPorAlias(alias);
        if (!u.isActivo()) throw new RuntimeException("El usuario está inactivo.");

        u.getBilletera().recargar(monto);
        u.getBilletera().registrarTransaccion("Recarga", monto);

        notificador.enviarNotificacion("Recarga de $" + monto, u.getEmail());
        repositorio.guardar();
    }

    public void retirar(String alias, double monto) throws UsuarioNoEncontradoException {
        if (monto <= 0) throw new IllegalArgumentException("El monto debe ser mayor que cero.");

        Usuario u = repositorio.buscarPorAlias(alias);
        if (!u.isActivo()) throw new RuntimeException("El usuario está inactivo.");

        if (u.getBilletera().getSaldo() < monto) {
            throw new SaldoInsuficienteException("Saldo insuficiente para el retiro.");
        }

        u.getBilletera().retirar(monto);
        u.getBilletera().registrarTransaccion("Retiro", monto);

        notificador.enviarNotificacion("Retiro de $" + monto, u.getEmail());
        repositorio.guardar();
    }

    public void transferir(String origen, String destino, double monto) throws UsuarioNoEncontradoException {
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

        o.getBilletera().registrarTransaccion("Transferencia enviada a @" + destino, monto);
        d.getBilletera().registrarTransaccion("Transferencia recibida de @" + origen, monto);

        notificador.enviarNotificacion("Enviaste $" + monto + " a @" + destino, o.getEmail());
        notificador.enviarNotificacion("Recibiste $" + monto + " de @" + origen, d.getEmail());

        repositorio.guardar();
    }

    public void pagarServicio(String alias, String idServicio) throws UsuarioNoEncontradoException {
        Usuario u = repositorio.buscarPorAlias(alias);
        if (!u.isActivo()) throw new RuntimeException("El usuario está inactivo.");

        Servicio s = repositorio.buscarServicioPorId(idServicio);
        if (s == null) throw new IllegalArgumentException("Servicio no encontrado: " + idServicio);

        double monto = s.calcularMontoPagar();

        if (u.getBilletera().getSaldo() < monto) {
            throw new SaldoInsuficienteException("Saldo insuficiente para pagar el servicio.");
        }

        u.getBilletera().retirar(monto);
        u.getBilletera().registrarTransaccion("Pago del servicio " + s.getNombre(), monto);

        notificador.enviarNotificacion("Pago del servicio " + s.getNombre() + " por $" + monto, u.getEmail());
        repositorio.guardar();
    }
}
