package billetera;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class RepositorioDAT implements IRepositorioUsuario {

    private final String rutaArchivo;
    private BilleteraData data;

    public RepositorioDAT(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        this.data = cargar();
    }

    private BilleteraData cargar() {
        File f = new File(rutaArchivo);
        if (!f.exists()) {
            return new BilleteraData(); // primera vez
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (BilleteraData) ois.readObject();
        } catch (Exception e) {
            // si el archivo está corrupto o hubo cambios de clases
            System.out.println("No se pudo leer el .dat, se creará uno nuevo. Detalle: " + e.getMessage());
            return new BilleteraData();
        }
    }

    @Override
    public void guardar() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(rutaArchivo))) {
            oos.writeObject(data);
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo .dat: " + e.getMessage(), e);
        }
    }

    // ===== Usuarios =====

    @Override
    public Usuario buscarPorAlias(String alias) throws UsuarioNoEncontradoException {
        Usuario u = data.getUsuarios().get(alias);
        if (u == null) throw new UsuarioNoEncontradoException("No se encontró usuario con alias: " + alias);
        return u;
    }

    @Override
    public void agregarUsuario(Usuario usuario) throws AliasDuplicadoException {
        String alias = usuario.getAlias();
        if (data.getUsuarios().containsKey(alias)) {
            throw new AliasDuplicadoException("El alias @" + alias + " ya está en uso.");
        }
        data.getUsuarios().put(alias, usuario);

        // Ajustar contador si llega un id alto
        try {
            int idNum = Integer.parseInt(usuario.getId());
            if (idNum > data.getUltimoIdUsuario()) data.setUltimoIdUsuario(idNum);
        } catch (NumberFormatException ignored) {}

        guardar();
    }

    @Override
    public String generarNuevoIdUsuario() {
        data.setUltimoIdUsuario(data.getUltimoIdUsuario() + 1);
        guardar();
        return String.valueOf(data.getUltimoIdUsuario());
    }

    @Override
    public List<Usuario> listarUsuarios() {
        return new ArrayList<>(data.getUsuarios().values());
    }

    // ===== Servicios =====

    @Override
    public void agregarServicio(Servicio servicio) {
        data.getServicios().put(servicio.getIdServicio(), servicio);

        // Ajustar contador si llega un id alto
        try {
            int idNum = Integer.parseInt(servicio.getIdServicio());
            if (idNum > data.getUltimoIdServicio()) data.setUltimoIdServicio(idNum);
        } catch (NumberFormatException ignored) {}

        guardar();
    }

    @Override
    public Servicio buscarServicioPorId(String idServicio) {
        return data.getServicios().get(idServicio);
    }

    @Override
    public List<Servicio> listarServicios() {
        return new ArrayList<>(data.getServicios().values());
    }

    @Override
    public String generarNuevoIdServicio() {
        data.setUltimoIdServicio(data.getUltimoIdServicio() + 1);
        guardar();
        return String.valueOf(data.getUltimoIdServicio());
    }

    @Override
    public boolean existeServicioConNombre(String nombre) {
        for (Servicio s : data.getServicios().values()) {
            if (s.getNombre().equalsIgnoreCase(nombre)) return true;
        }
        return false;
    }
}
