package billetera;

public abstract class Servicio {

    private final String idServicio;
    private final String nombre;

    public Servicio(String idServicio, String nombre) {
        this.idServicio = idServicio;
        this.nombre = nombre;
    }

    public String getIdServicio() { return idServicio; }
    public String getNombre() { return nombre; }

    // Ahora el monto NO depende de consumo, es costo fijo
    public abstract double calcularMontoPagar();

    @Override
    public String toString() {
        // Así se verá en el combo: "1 - Agua"
        return idServicio + " - " + nombre;
    }
}
