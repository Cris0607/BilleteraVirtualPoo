package billetera;

import java.io.Serializable;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String nombre;
    private final String alias;
    private final String email;
    private boolean activo;
    private final Billetera billetera;

    public Usuario(String id, String nombre, String alias, String email, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.alias = alias;
        this.email = email;
        this.activo = activo;
        this.billetera = new Billetera();
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getAlias() { return alias; }
    public String getEmail() { return email; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public Billetera getBilletera() { return billetera; }
}
