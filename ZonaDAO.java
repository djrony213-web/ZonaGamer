package com.example.zonagamer.Controller;

import com.example.zonagamer.Clases.Cliente;
import com.example.zonagamer.Clases.Juego;
import com.example.zonagamer.Clases.JuegoConsola;
import com.example.zonagamer.Clases.JuegoPC;
import com.example.zonagamer.Dao.PersistenciaException;
import com.example.zonagamer.Dao.ZonaDAO;
import com.example.zonagamer.Dao.ZonaDAOIMPL;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;

public class ControllerZ {

    // Cliente
    @FXML private TextField txtRut;
    @FXML private TextField txtDv;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;

    // Juego
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigoVenta;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtEstudio;
    @FXML private TextField txtAnio;
    @FXML private TextField txtTamanoGB;

    // PC
    @FXML private TitledPane panePC;
    @FXML private TextField txtPlataforma;
    @FXML private TextField txtRam;

    // Consola
    @FXML private TitledPane paneConsola;
    @FXML private TextField txtCantTuchos;
    @FXML private CheckBox chkCompatible;

    // Controles
    @FXML private Button btnRegistrar;
    @FXML private Label lblMensaje;

    // Tabla
    @FXML private TableView<Juego> tabla;
    @FXML private TableColumn<Juego, String> colCodigo;
    @FXML private TableColumn<Juego, String> colTipo;
    @FXML private TableColumn<Juego, String> colTitulo;
    @FXML private TableColumn<Juego, String> colCliente;
    @FXML private TableColumn<Juego, String> colEstado;
    @FXML private TableColumn<Juego, String> colCosto;

    // Conexión con la capa de acceso a datos (Oracle)
    private final ZonaDAO dao = new ZonaDAOIMPL();
    private final ObservableList<Juego> lista = FXCollections.observableArrayList();
    private Juego editando = null;

    @FXML
    public void initialize() {
        cbTipo.getItems().addAll("PC", "CONSOLA");
        tabla.setItems(lista);

        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoVenta()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colTitulo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitulo()));
        colCliente.setCellValueFactory(d -> {
            Cliente c = d.getValue().getCliente();
            String texto = (c != null) ? c.getRutCompleto() : "";
            return new SimpleStringProperty(texto);
        });
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colCosto.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().calcularCosto())));

        cbTipo.setOnAction(e -> actualizarSecciones());
        actualizarSecciones();

        // Carga inicial desde Oracle al abrir la aplicación
        cargarDesdeBaseDatos();
    }

    @FXML
    private void onRegistrar() {
        try {
            Cliente cliente = new Cliente(
                    txtRut.getText(),
                    txtDv.getText(),
                    txtNombreCliente.getText(),
                    txtCorreo.getText(),
                    txtTelefono.getText()
            );

            String tipo = cbTipo.getValue();
            if (tipo == null) {
                lblMensaje.setText("Selecciona un tipo de juego.");
                return;
            }

            String codigo = txtCodigoVenta.getText();
            String titulo = txtTitulo.getText();
            String estudio = txtEstudio.getText();
            int anio = Integer.parseInt(txtAnio.getText().trim());
            int tamGB = Integer.parseInt(txtTamanoGB.getText().trim());

            String estadoActual = (editando != null) ? editando.getEstado() : "Reservado";

            Juego juego;
            if ("PC".equals(tipo)) {
                juego = new JuegoPC(
                        codigo, titulo, estudio, anio, tamGB,
                        estadoActual, cliente,
                        txtPlataforma.getText(),
                        Integer.parseInt(txtRam.getText().trim())
                );
            } else {
                juego = new JuegoConsola(
                        codigo, titulo, estudio, anio, tamGB,
                        estadoActual, cliente,
                        chkCompatible.isSelected(),
                        Integer.parseInt(txtCantTuchos.getText().trim())
                );
            }

            // Mantiene el estado si se estaba editando una venta avanzada
            while (!juego.getEstado().equals(estadoActual) && !"Entregado".equals(juego.getEstado())) {
                juego.avanzarEstado();
            }

            if (editando == null) {
                dao.insertar(juego); // Guarda en Oracle
                lblMensaje.setText("Venta registrada en Oracle correctamente.");
            } else {
                dao.actualizar(juego); // Actualiza en Oracle
                editando = null;
                btnRegistrar.setText("Registrar");
                txtCodigoVenta.setDisable(false);
                lblMensaje.setText("Venta actualizada en Oracle correctamente.");
            }

            cargarDesdeBaseDatos();
            limpiar();
        } catch (NumberFormatException e) {
            lblMensaje.setText("Revisa que los campos numéricos tengan números.");
        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Juego sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            lblMensaje.setText("Selecciona una fila.");
            return;
        }
        try {
            sel.avanzarEstado();
            dao.actualizar(sel); // Guarda el nuevo estado en Oracle
            tabla.refresh();
            lblMensaje.setText("Nuevo estado guardado en Oracle: " + sel.getEstado());
        } catch (IllegalStateException | IllegalArgumentException | PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Juego sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            lblMensaje.setText("Selecciona una fila.");
            return;
        }

        editando = sel;
        btnRegistrar.setText("Guardar");
        txtCodigoVenta.setDisable(true); // Evita cambiar la clave de búsqueda del UPDATE

        Cliente c = sel.getCliente();
        txtRut.setText(c.getRUT());
        txtDv.setText(c.getDv());
        txtNombreCliente.setText(c.getNom());
        txtCorreo.setText(c.getCorreo());
        txtTelefono.setText(c.getTele());

        cbTipo.setValue(sel.getTipo());
        txtCodigoVenta.setText(sel.getCodigoVenta());
        txtTitulo.setText(sel.getTitulo());
        txtEstudio.setText(sel.getEstudio());
        txtAnio.setText(String.valueOf(sel.getAnioLanzamiento()));
        txtTamanoGB.setText(String.valueOf(sel.getTamaGB()));

        if (sel instanceof JuegoPC pc) {
            txtPlataforma.setText(pc.getPlata());
            txtRam.setText(String.valueOf(pc.getRam()));
            txtCantTuchos.clear();
            chkCompatible.setSelected(false);
        } else if (sel instanceof JuegoConsola con) {
            txtCantTuchos.setText(String.valueOf(con.getCanTuchos()));
            chkCompatible.setSelected(con.isCompa());
            txtPlataforma.clear();
            txtRam.clear();
        }

        actualizarSecciones();
    }

    @FXML
    private void onCancelar() {
        editando = null;
        btnRegistrar.setText("Registrar");
        txtCodigoVenta.setDisable(false);
        limpiar();
    }

    @FXML
    private void onEliminar() {
        Juego sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            lblMensaje.setText("Selecciona una fila.");
            return;
        }
        try {
            dao.eliminar(sel.getCodigoVenta()); // Elimina de Oracle
            if (sel == editando) {
                editando = null;
                btnRegistrar.setText("Registrar");
                txtCodigoVenta.setDisable(false);
            }
            lista.remove(sel);
            lblMensaje.setText("Eliminado de Oracle.");
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    private void cargarDesdeBaseDatos() {
        try {
            lista.setAll(dao.obtenerTodo());
            tabla.refresh();
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    private void actualizarSecciones() {
        String tipo = cbTipo.getValue();
        boolean esPC = "PC".equals(tipo);
        boolean esConsola = "CONSOLA".equals(tipo);

        panePC.setVisible(esPC);
        panePC.setManaged(esPC);
        panePC.setExpanded(esPC);

        paneConsola.setVisible(esConsola);
        paneConsola.setManaged(esConsola);
        paneConsola.setExpanded(esConsola);
    }

    private void limpiar() {
        txtRut.clear();
        txtDv.clear();
        txtNombreCliente.clear();
        txtCorreo.clear();
        txtTelefono.clear();
        cbTipo.getSelectionModel().clearSelection();
        txtCodigoVenta.clear();
        txtTitulo.clear();
        txtEstudio.clear();
        txtAnio.clear();
        txtTamanoGB.clear();
        txtPlataforma.clear();
        txtRam.clear();
        txtCantTuchos.clear();
        chkCompatible.setSelected(false);
        actualizarSecciones();
    }
}CONTROLLER

package com.example.zonagamer.Dao;

public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}PERSISTENCIAEXEPTION

package com.example.zonagamer.Dao;

import com.example.zonagamer.Clases.Juego;
import java.util.List;

public interface ZonaDAO {
    List<Juego> obtenerTodo() throws PersistenciaException;

    void insertar(Juego juego) throws PersistenciaException;

    void actualizar(Juego juego) throws PersistenciaException;

    void eliminar(String codigoVenta) throws PersistenciaException;
}
