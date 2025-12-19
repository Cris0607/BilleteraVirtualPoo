package billetera;

import java.util.List;

public interface IRepositorioUsuario {

    // ===== Usuarios =====
    Usuario buscarPorAlias(String alias) throws UsuarioNoEncontradoException;

    void agregarUsuario(Usuario usuario) throws AliasDuplicadoException;

    String generarNuevoIdUsuario();

    List<Usuario> listarUsuarios();

    // ===== Servicios =====
    void agregarServicio(Servicio servicio);

    Servicio buscarServicioPorId(String idServicio);

    List<Servicio> listarServicios();

    String generarNuevoIdServicio();

    boolean existeServicioConNombre(String nombre);

    // ===== Persistencia =====
    void guardar();
}
