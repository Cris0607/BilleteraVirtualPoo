package billetera;

import java.util.ArrayList;
import java.util.List;

public class Billetera {

    private double saldo = 0.0;
    private final List<Transaccion> historial = new ArrayList<>();

    public double getSaldo() {
        return saldo;
    }

    public void recargar(double monto) {
        saldo += monto;
    }

    public void retirar(double monto) {
        saldo -= monto;
    }

    public void registrarTransaccion(String tipo, double monto) {
        historial.add(new Transaccion(tipo, monto));
    }

    public List<Transaccion> getHistorial() {
        return historial;
    }
}
