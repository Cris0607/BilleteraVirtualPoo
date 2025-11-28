package billetera;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaccion {

    private final String tipo;
    private final double monto;
    private final LocalDateTime fecha;

    public Transaccion(String tipo, double monto) {
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = LocalDateTime.now();
    }

    public String getTipo() { return tipo; }

    public double getMonto() { return monto; }

    public LocalDateTime getFecha() { return fecha; }

    @Override
    public String toString() {
        return tipo + " de $" + monto +
                " | Fecha: " + fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }
}
