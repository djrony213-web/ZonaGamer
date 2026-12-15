package com.example.zonagamer.Clases;

public abstract class Juego {

    private String codigoVenta;
    private String titulo;
    private String estudio;
    private int anioLanzamiento;
    private int tamaGB;
    private String estado;
    private Cliente cliente;

    public Juego(String codigoVenta, String titulo, String estudio, int anioLanzamiento, int tamaGB, String estado, Cliente cliente) {
        setCodigoVenta(codigoVenta);
        setTitulo(titulo);
        setEstudio(estudio);
        setAnioLanzamiento(anioLanzamiento);
        setTamaGB(tamaGB);
        this.estado = "Reservado";
        setCliente(cliente);
    }

    public String getCodigoVenta() {
        return codigoVenta;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getEstudio() {
        return estudio;
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public int getTamaGB() {
        return tamaGB;
    }

    public String getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCodigoVenta(String codigoVenta) {
        if (codigoVenta == null || codigoVenta.isBlank()) {
            throw new IllegalArgumentException("El codigo de venta es obligatorio.");
        }
        this.codigoVenta = codigoVenta.trim().toUpperCase();
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El titulo del juego es obligatorio.");
        }
        if (titulo.trim().length() > 60) {
            throw new IllegalArgumentException("El titulo no puede tener mas de 60 caracteres");
        }
        this.titulo = titulo.trim();
    }

    public void setEstudio(String estudio) {
        if (estudio == null || estudio.isBlank()) {
            throw new IllegalArgumentException("El estudio es obligatorio.");
        }
        if (estudio.trim().length() > 40) {
            throw new IllegalArgumentException("El estudio no puede tener mas de 40 caracteres");
        }
        this.estudio = estudio.trim();
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        if (anioLanzamiento < 1980 || anioLanzamiento > 2026) {
            throw new IllegalArgumentException("El año debe estar entre 1980 y 2026.");
        }
        this.anioLanzamiento = anioLanzamiento;
    }

    public void setTamaGB(int tamaGB) {
        if (tamaGB <= 0 || tamaGB > 300) {
            throw new IllegalArgumentException("El tamaño debe ser mayor que 0 y hasta 300 GB.");
        }
        this.tamaGB = tamaGB;
    }

    public void setEstado(String estado) {
        if ("Reservado".equals(this.estado) && "Pagado".equals(estado)) {
            this.estado = estado;
            return;
        }
        if ("Pagado".equals(this.estado) && "Despachado".equals(estado)) {
            this.estado = estado;
            return;
        }
        if ("Despachado".equals(this.estado) && "Entregado".equals(estado)) {
            this.estado = estado;
            return;
        }
        throw new IllegalArgumentException("Estado no válido o fuera de orden.");
    }

    public void avanzarEstado() {
        if ("Reservado".equals(this.estado)) {
            setEstado("Pagado");
        } else if ("Pagado".equals(this.estado)) {
            setEstado("Despachado");
        } else if ("Despachado".equals(this.estado)) {
            setEstado("Entregado");
        } else {
            throw new IllegalStateException("La venta ya se encuentra Entregada.");
        }
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente.");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();

    public abstract double calcularCosto();
}
