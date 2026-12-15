package com.example.zonagamer.Dao;

import com.example.zonagamer.Clases.Cliente;
import com.example.zonagamer.Clases.Juego;
import com.example.zonagamer.Clases.JuegoConsola;
import com.example.zonagamer.Clases.JuegoPC;
import com.example.zonagamer.Conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ZonaDAOIMPL implements ZonaDAO {

    /** Une cada juego con su tipo y con los datos del cliente asociado. */
    private static final String SQL_SELECCIONAR_TODOS =
            "SELECT j.id_juego, j.codigo_venta, t.descripcion AS tipo_descripcion, "
                    + "c.id_cliente, c.rut, c.dv, c.nombre AS nombre_cliente, c.correo, c.telefono, "
                    + "j.titulo, j.estudio, j.anio_lanzamiento, j.tamano_gb, j.estado, "
                    + "j.ram, j.plata, j.compa, j.can_tuchos "
                    + "FROM juego j "
                    + "JOIN tipo_juego t ON t.id_tipo = j.id_tipo "
                    + "JOIN cliente c ON c.id_cliente = j.id_cliente "
                    + "ORDER BY j.id_juego";

    /** Busca si el cliente ya está registrado por su RUT y DV. */
    private static final String SQL_BUSCAR_CLIENTE =
            "SELECT id_cliente FROM cliente WHERE rut = ? AND dv = ?";

    /** Inserta un cliente nuevo cuando su RUT no existe en la tabla. */
    private static final String SQL_INSERTAR_CLIENTE =
            "INSERT INTO cliente (rut, dv, nombre, correo, telefono) VALUES (?, ?, ?, ?, ?)";

    /** Actualiza los datos de contacto de un cliente existente. */
    private static final String SQL_ACTUALIZAR_CLIENTE =
            "UPDATE cliente SET nombre = ?, correo = ?, telefono = ? WHERE id_cliente = ?";

    /** Inserta el juego usando UPPER(descripcion) = UPPER(?) para evitar problemas con 'CONSOLA' vs 'Consola'. */
    private static final String SQL_INSERTAR_JUEGO =
            "INSERT INTO juego (codigo_venta, id_tipo, id_cliente, titulo, estudio, "
                    + "anio_lanzamiento, tamano_gb, estado, ram, plata, compa, can_tuchos) "
                    + "VALUES (?, (SELECT id_tipo FROM tipo_juego WHERE UPPER(descripcion) = UPPER(?)), "
                    + "?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    /** Actualiza el juego buscando por su codigo_venta (o por id_juego si agregas ese atributo a Juego). */
    private static final String SQL_ACTUALIZAR_JUEGO =
            "UPDATE juego SET id_tipo = (SELECT id_tipo FROM tipo_juego WHERE UPPER(descripcion) = UPPER(?)), "
                    + "id_cliente = ?, titulo = ?, estudio = ?, anio_lanzamiento = ?, tamano_gb = ?, estado = ?, "
                    + "ram = ?, plata = ?, compa = ?, can_tuchos = ? "
                    + "WHERE codigo_venta = ?";

    /** Elimina el juego por su código de venta, tal como lo define la interfaz ZonaDAO. */
    private static final String SQL_ELIMINAR_JUEGO =
            "DELETE FROM juego WHERE codigo_venta = ?";

    // ---------------------------------------------------------------- lectura

    @Override
    public List<Juego> obtenerTodo() throws PersistenciaException {
        List<Juego> juegos = new ArrayList<>();
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(SQL_SELECCIONAR_TODOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("dv"),
                        rs.getString("nombre_cliente"),
                        rs.getString("correo"),
                        rs.getString("telefono")
                );

                String tipo = rs.getString("tipo_descripcion");
                String codigoVenta = rs.getString("codigo_venta");
                String titulo = rs.getString("titulo");
                String estudio = rs.getString("estudio");
                int anioLanzamiento = rs.getInt("anio_lanzamiento");
                int tamanoGb = rs.getInt("tamano_gb");
                String estado = rs.getString("estado");

                Juego juego;
                if ("PC".equalsIgnoreCase(tipo)) {
                    juego = new JuegoPC(
                            codigoVenta, titulo, estudio, anioLanzamiento, tamanoGb,
                            estado, cliente,
                            rs.getString("plata"),
                            rs.getInt("ram")
                    );
                } else {
                    juego = new JuegoConsola(
                            codigoVenta, titulo, estudio, anioLanzamiento, tamanoGb,
                            estado, cliente,
                            rs.getBoolean("compa"),
                            rs.getInt("can_tuchos")
                    );
                }

                // Sincroniza el estado real desde Oracle (en caso de ser Pagado, Despachado o Entregado)
                sincronizarEstadoDesdeBD(juego, estado);
                juegos.add(juego);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los juegos desde la base de datos.", e);
        }
        return juegos;
    }

    // ---------------------------------------------------------------- inserción

    @Override
    public void insertar(Juego juego) throws PersistenciaException {
        try (Connection con = conectar()) {
            con.setAutoCommit(false); // Inicia transacción para guardar cliente + juego juntos
            try {
                int idCliente = obtenerORegistrarCliente(con, juego.getCliente());

                try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_JUEGO)) {
                    ps.setString(1, juego.getCodigoVenta());
                    ps.setString(2, juego.getTipo());
                    ps.setInt(3, idCliente);
                    ps.setString(4, juego.getTitulo());
                    ps.setString(5, juego.getEstudio());
                    ps.setInt(6, juego.getAnioLanzamiento());
                    ps.setInt(7, juego.getTamaGB());
                    ps.setString(8, juego.getEstado());
                    asignarDatosPropios(ps, 9, juego); // marcadores 9 a 12
                    ps.executeUpdate();
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la venta " + juego.getCodigoVenta()
                    + " en la base de datos: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------- actualización

    @Override
    public void actualizar(Juego juego) throws PersistenciaException {
        int filasModificadas;
        try (Connection con = conectar()) {
            con.setAutoCommit(false);
            try {
                int idCliente = obtenerORegistrarCliente(con, juego.getCliente());

                try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_JUEGO)) {
                    ps.setString(1, juego.getTipo());
                    ps.setInt(2, idCliente);
                    ps.setString(3, juego.getTitulo());
                    ps.setString(4, juego.getEstudio());
                    ps.setInt(5, juego.getAnioLanzamiento());
                    ps.setInt(6, juego.getTamaGB());
                    ps.setString(7, juego.getEstado());
                    asignarDatosPropios(ps, 8, juego); // marcadores 8 a 11
                    ps.setString(12, juego.getCodigoVenta());
                    filasModificadas = ps.executeUpdate();
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la venta " + juego.getCodigoVenta()
                    + " en la base de datos: " + e.getMessage(), e);
        }

        if (filasModificadas == 0) {
            throw new PersistenciaException("No fue posible actualizar la venta " + juego.getCodigoVenta()
                    + ": no existe en la base de datos.");
        }
    }

    // ---------------------------------------------------------------- eliminación

    @Override
    public void eliminar(String codigoVenta) throws PersistenciaException {
        int filasEliminadas;
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR_JUEGO)) {

            ps.setString(1, codigoVenta);
            filasEliminadas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la venta " + codigoVenta
                    + " de la base de datos.", e);
        }

        if (filasEliminadas == 0) {
            throw new PersistenciaException("No fue posible eliminar la venta " + codigoVenta
                    + ": ya no existe en la base de datos.");
        }
    }

    // ---------------------------------------------------------------- apoyo

    private Connection conectar() throws PersistenciaException {
        try {
            return ConexionBD.getConnection();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos.", e);
        }
    }

    /**
     * Busca el cliente por RUT y DV. Si existe, actualiza sus datos y retorna su ID.
     * Si no existe, lo inserta en Oracle y recupera el ID generado automáticamente.
     */
    private int obtenerORegistrarCliente(Connection con, Cliente cliente) throws SQLException {
        try (PreparedStatement psBuscar = con.prepareStatement(SQL_BUSCAR_CLIENTE)) {
            psBuscar.setString(1, cliente.getRUT());
            psBuscar.setString(2, cliente.getDv());

            try (ResultSet rs = psBuscar.executeQuery()) {
                if (rs.next()) {
                    int idExistente = rs.getInt("id_cliente");
                    try (PreparedStatement psAct = con.prepareStatement(SQL_ACTUALIZAR_CLIENTE)) {
                        psAct.setString(1, cliente.getNom());
                        psAct.setString(2, cliente.getCorreo());
                        psAct.setString(3, cliente.getTele());
                        psAct.setInt(4, idExistente);
                        psAct.executeUpdate();
                    }
                    return idExistente;
                }
            }
        }

        // Si el cliente no existe, se inserta y se recupera su ID autogenerado
        try (PreparedStatement psIns = con.prepareStatement(SQL_INSERTAR_CLIENTE, new String[]{"id_cliente"})) {
            psIns.setString(1, cliente.getRUT());
            psIns.setString(2, cliente.getDv());
            psIns.setString(3, cliente.getNom());
            psIns.setString(4, cliente.getCorreo());
            psIns.setString(5, cliente.getTele());
            psIns.executeUpdate();

            try (ResultSet rsKeys = psIns.getGeneratedKeys()) {
                if (rsKeys.next()) {
                    return rsKeys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID generado para el cliente.");
    }

    /**
     * Asigna los cuatro marcadores propios de cada tipo en el orden:
     * ram, plata, compa, can_tuchos (cumpliendo con ck_juego_tipo_campos).
     */
    private void asignarDatosPropios(PreparedStatement ps, int posicion, Juego juego) throws SQLException {
        if (juego instanceof JuegoPC pc) {
            ps.setInt(posicion, pc.getRam());
            ps.setString(posicion + 1, pc.getPlata());
            ps.setNull(posicion + 2, Types.INTEGER);
            ps.setNull(posicion + 3, Types.INTEGER);
        } else if (juego instanceof JuegoConsola consola) {
            ps.setNull(posicion, Types.INTEGER);
            ps.setNull(posicion + 1, Types.VARCHAR);
            ps.setBoolean(posicion + 2, consola.isCompa());
            ps.setInt(posicion + 3, consola.getCanTuchos());
        }
    }

    /**
     * Avanza el estado del objeto recién instanciado (que parte en "Reservado")
     * hasta que coincida con el estado guardado en Oracle.
     */
    private void sincronizarEstadoDesdeBD(Juego juego, String estadoBD) {
        while (!juego.getEstado().equals(estadoBD) && !"Entregado".equals(juego.getEstado())) {
            juego.avanzarEstado();
        }
    }
}
