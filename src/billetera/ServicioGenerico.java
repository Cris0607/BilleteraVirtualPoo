package billetera;

public class ServicioGenerico extends Servicio {

    private final double costoBase;

    public ServicioGenerico(String idServicio, String nombre, double costoBase) {
        super(idServicio, nombre);
        this.costoBase = costoBase;
    }

    @Override
    public double calcularMontoPagar() {
        // Costo fijo
        return costoBase;
    }

    public double getCostoBase() {
        return costoBase;
    }
}
