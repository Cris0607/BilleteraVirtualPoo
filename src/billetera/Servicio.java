package billetera;

import java.io.Serializable;

public abstract class Servicio implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idServicio;
    private final String nombre;

    public Servicio(String idServicio, String nombre) {
        this.idServicio = idServicio;
        this.nombre = nombre;
    }

    public String getIdServicio() { return idServicio; }
    public String getNombre() { return nombre; }

    public abstract double calcularMontoPagar();

    @Override
    public String toString() {
        return idServicio + " - " + nombre;
    }
}
