package billetera;

public class ServicioGenerico extends Servicio {
    private static final long serialVersionUID = 1L;

    private final double costoBase;

    public ServicioGenerico(String idServicio, String nombre, double costoBase) {
        super(idServicio, nombre);
        this.costoBase = costoBase;
    }

    @Override
    public double calcularMontoPagar() {
        return costoBase;
    }

    public double getCostoBase() {
        return costoBase;
    }
}
