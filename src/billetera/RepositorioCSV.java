package billetera;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class RepositorioCSV implements IRepositorioUsuario {

    private int ultimoId = 0;
    private final Map<String, Usuario> usuariosEnMemoria = new HashMap<>();

    @Override
    public Usuario buscarPorAlias(String alias) throws UsuarioNoEncontradoException {
        Usuario u = usuariosEnMemoria.get(alias);
        if (u == null) {
            throw new UsuarioNoEncontradoException("No existe alias: " + alias);
        }
        return u;
    }

    @Override
    public List<Usuario> cargarDesdeCSV(String rutaArchivo) throws ArchivoInvalidoException {
        List<Usuario> resultado = new ArrayList<>();
        List<String> lineas;

        try {
            lineas = Files.readAllLines(Paths.get(rutaArchivo));
        } catch (IOException e) {
            throw new ArchivoInvalidoException("Error leyendo archivo", -1);
        }

        int lineaNumero = 0;
        for (String linea : lineas) {
            lineaNumero++;

            if (lineaNumero == 1 && linea.toLowerCase().contains("id")) continue;
            if (linea.trim().isEmpty()) continue;

            String[] partes = linea.split(",");
            if (partes.length < 4) {
                throw new ArchivoInvalidoException("Línea inválida", lineaNumero);
            }

            String id = partes[0].trim();
            String nombre = partes[1].trim();
            String alias = partes[2].trim();
            String email = partes[3].trim();

            boolean activo = partes.length >= 5
                    ? Boolean.parseBoolean(partes[4].trim())
                    : true;

            try {
                int idNum = Integer.parseInt(id);
                if (idNum > ultimoId) ultimoId = idNum;
            } catch (NumberFormatException ignored) {}

            if (usuariosEnMemoria.containsKey(alias)) {
                throw new ArchivoInvalidoException("Alias duplicado", lineaNumero);
            }

            Usuario u = new Usuario(id, nombre, alias, email, activo);
            usuariosEnMemoria.put(alias, u);
            resultado.add(u);
        }

        return resultado;
    }

    @Override
    public String generarNuevoId() {
        ultimoId++;
        return String.valueOf(ultimoId);
    }

    @Override
    public void agregarUsuario(Usuario usuario) {
        if (usuariosEnMemoria.containsKey(usuario.getAlias())) {
            throw new AliasDuplicadoException("Alias ya existe");
        }
        usuariosEnMemoria.put(usuario.getAlias(), usuario);
    }

    public List<Usuario> listarUsuarios() {
        return new ArrayList<>(usuariosEnMemoria.values());
    }
}
