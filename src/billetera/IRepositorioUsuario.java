package billetera;

import java.util.List;

public interface IRepositorioUsuario {

    Usuario buscarPorAlias(String alias) throws UsuarioNoEncontradoException;

    List<Usuario> cargarDesdeCSV(String rutaArchivo) throws ArchivoInvalidoException;

    String generarNuevoId();

    void agregarUsuario(Usuario usuario);

    List<Usuario> listarUsuarios();
}
