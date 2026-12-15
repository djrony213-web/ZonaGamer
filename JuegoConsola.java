import com.example.zonagamer.Interface.Resumible;

public class JuegoConsola extends Juego implements Resumible {

    private static final String TIPO = "CONSOLA";
    private static final double COSTO_BASE = 20000;
    private static final double DISCO_DES = 6000;

    private boolean compa;
    private int canTuchos;

    public JuegoConsola(String codigoVenta, String titulo, String estudio, int anioLanzamiento, int tamaGB, String estado, Cliente cliente, boolean compa, int canTuchos) {
        super(codigoVenta, titulo, estudio, anioLanzamiento, tamaGB, estado, cliente);
        setCompa(compa);
        setCanTuchos(canTuchos);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCosto() {
        int adicionales = canTuchos - 1;
        if (adicionales < 0) {
            adicionales = 0;
        }
        return COSTO_BASE + (adicionales * DISCO_DES);
    }

    public boolean isCompa() {
        return compa;
    }

    public int getCanTuchos() {
        return canTuchos;
    }

    public void setCompa(boolean compa) {
        this.compa = compa;
    }

    public void setCanTuchos(int canTuchos) {
        if (canTuchos < 1) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1.");
        }
        this.canTuchos = canTuchos;
    }

    @Override
    public String generarResumenCompra() {
        String clienteTexto = (getCliente() != null) ? getCliente().toString() : "Sin cliente";
        String compatibilidadTexto = compa ? "Sí" : "No";

        return "=== RESUMEN DE COMPRA ===\n"
                + "Código de venta: " + getCodigoVenta() + "\n"
                + "Título: " + getTitulo() + "\n"
                + "Tipo: " + getTipo() + "\n"
                + "Retrocompatible: " + compatibilidadTexto + " | Cantidad: " + canTuchos + "\n"
                + "Cliente: " + clienteTexto + "\n"
                + "Precio final: $" + (int) calcularCosto();
    }
}
