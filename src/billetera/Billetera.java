package billetera;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Billetera implements Serializable {
    private static final long serialVersionUID = 1L;

    private double saldo = 0.0;
    private final List<Transaccion> historial = new ArrayList<>();

    public double getSaldo() { return saldo; }

    public void recargar(double monto) { saldo += monto; }

    public void retirar(double monto) { saldo -= monto; }

    public void registrarTransaccion(String tipo, double monto) {
        historial.add(new Transaccion(tipo, monto));
    }

    public List<Transaccion> getHistorial() { return historial; }
}
