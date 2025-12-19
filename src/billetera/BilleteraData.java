package billetera;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class BilleteraData implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, Usuario> usuarios = new HashMap<>();   // alias -> Usuario
    private Map<String, Servicio> servicios = new HashMap<>(); // idServicio -> Servicio

    private int ultimoIdUsuario = 0;
    private int ultimoIdServicio = 0;

    public Map<String, Usuario> getUsuarios() {
        return usuarios;
    }

    public Map<String, Servicio> getServicios() {
        return servicios;
    }

    public int getUltimoIdUsuario() {
        return ultimoIdUsuario;
    }

    public void setUltimoIdUsuario(int ultimoIdUsuario) {
        this.ultimoIdUsuario = ultimoIdUsuario;
    }

    public int getUltimoIdServicio() {
        return ultimoIdServicio;
    }

    public void setUltimoIdServicio(int ultimoIdServicio) {
        this.ultimoIdServicio = ultimoIdServicio;
    }
}
