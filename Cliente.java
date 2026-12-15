public class Cliente {

    private String RUT;
    private String dv;
    private String nom;
    private String correo;
    private String tele;

    //Bob
    public Cliente(String RUT,String dv, String nom, String correo, String tele) {
        setRUT(RUT);
        setDv(dv);
        setNom(nom);
        setCorreo(correo);
        setTele(tele);
    }

    //Getter
    public String getRUT() {
        return RUT;
    }

    public String getDv(){
        return dv;
    }

    public String getNom() {
        return nom;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTele() {
        return tele;
    }

    //Setter
    public void setRUT(String RUT) {
        if (RUT == null || RUT.isBlank()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }
        this.RUT = RUT.trim();
    }

    public void setDv(String dv) {
        if (dv == null || dv.isBlank()) {
            throw new IllegalArgumentException("El digito verificador es obligatorio.");
        }
        this.dv = dv.trim().toUpperCase();
    }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        this.nom = nom.trim().toUpperCase();
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo no puede estar vacío.");
        }
        this.correo = correo.trim().toLowerCase();
    }

    public void setTele(String tele) {
        if (tele == null || tele.isBlank()) {
            throw new IllegalArgumentException("El telefono del cliente no puede estar vacío.");
        }
        String limpio = tele.trim();
        if (limpio.length() != 9) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.tele = limpio;
    }

    public String getRutCompleto() {
        return RUT + "-" + dv;
    }
}
