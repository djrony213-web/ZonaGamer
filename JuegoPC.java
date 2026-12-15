import com.example.zonagamer.Interface.Resumible;

public class JuegoPC extends Juego implements Resumible {

    private static final String TIPO = "PC";
    private static final double COSTO_BASE = 10000;
    private static final double RECARGO_STEAM = 3000;
    private static final double RECARGO_RAM = 4000;

    private String plata;
    private int ram;

    public JuegoPC(String codigoVenta, String titulo, String estudio, int anioLanzamiento,
                   int tamaGB, String estado, Cliente cliente, String plata, int ram) {
        super(codigoVenta, titulo, estudio, anioLanzamiento, tamaGB, estado, cliente);
        setPlata(plata);
        setRam(ram);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCosto() {
        double costo = COSTO_BASE;
        if ("Steam".equalsIgnoreCase(plata)) {
            costo += RECARGO_STEAM;
        }
        if (ram >= 16) {
            costo += RECARGO_RAM;
        }
        return costo;
    }

    public String getPlata() {
        return plata;
    }

    public int getRam() {
        return ram;
    }

    public void setPlata(String plata) {
        if (plata == null || plata.isBlank()) {
            throw new IllegalArgumentException("La plataforma de activación es obligatoria.");
        }
        String limpia = plata.trim();
        if ("Steam".equalsIgnoreCase(limpia)) {
            this.plata = "Steam";
        } else if ("Epic Games".equalsIgnoreCase(limpia)) {
            this.plata = "Epic Games";
        } else if ("GOG".equalsIgnoreCase(limpia)) {
            this.plata = "GOG";
        } else {
            throw new IllegalArgumentException("Plataforma no válida (Steam, Epic Games o GOG).");
        }
    }

    public void setRam(int ram) {
        if (ram < 2 || ram > 64) {
            throw new IllegalArgumentException("La RAM mínima debe estar entre 2 y 64 GB.");
        }
        this.ram = ram;
    }

    @Override
    public String generarResumenCompra() {
        String clienteTexto = (getCliente() != null) ? getCliente().toString() : "Sin cliente";

        return "=== RESUMEN DE COMPRA ===\n"
                + "Código de venta: " + getCodigoVenta() + "\n"
                + "Título: " + getTitulo() + "\n"
                + "Tipo: " + getTipo() + "\n"
                + "Plataforma: " + plata + " | RAM mínima: " + ram + " GB\n"
                + "Cliente: " + clienteTexto + "\n"
                + "Precio final: $" + (int) calcularCosto();
    }
}
