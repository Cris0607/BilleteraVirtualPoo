package billetera;

public class ArchivoInvalidoException extends Exception {

    private final int linea;

    public ArchivoInvalidoException(String mensaje, int linea) {
        super(mensaje + " (línea " + linea + ")");
        this.linea = linea;
    }

    public int getLinea() { return linea; }
}
