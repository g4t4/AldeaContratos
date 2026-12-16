package cl.duoc.aldea.dao;

import cl.duoc.aldea.config.ConexionBD;
import cl.duoc.aldea.model.Contrato;
import cl.duoc.aldea.model.ContratoConstruccion;
import cl.duoc.aldea.model.ContratoRecoleccion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Implementación concreta del DAO sobre MySQL/MariaDB.
// ✔ ENTREGADO: listar() como EJEMPLO MODELO (try-with-resources + PreparedStatement + ciclo).
public class ContratoMySQLDAO implements ContratoDAO {

    private static final String SQL_LISTAR =
            "SELECT id, codigo, descripcion, tipo, unidades, recompensa_base, completado "
            + "FROM contratos ORDER BY id";

    private static final String SQL_GUARDAR =
            "INSERT INTO contratos (codigo, descripcion, tipo, unidades, recompensa_base, completado) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_COMPLETAR =
            "UPDATE contratos SET completado = TRUE WHERE id = ? AND completado = FALSE";

    // ✔ EJEMPLO ENTREGADO: lee todas las filas y crea un objeto por fila.
    @Override
    public List<Contrato> listar() {
        List<Contrato> contratos = new ArrayList<>();
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                contratos.add(crearDesdeFila(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar contratos: " + e.getMessage(), e);
        }
        return contratos;
    }

    @Override
    public void guardar(Contrato contrato) {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_GUARDAR)) {
            ps.setString(1, contrato.getCodigo());
            ps.setString(2, contrato.getDescripcion());
            ps.setString(3, contrato.getTipo());
            ps.setInt(4, contrato.getUnidades());
            ps.setInt(5, contrato.getRecompensaBase());
            ps.setBoolean(6, contrato.isCompletado());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo guardar el contrato.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el contrato: " + e.getMessage(), e);
        }
    }

    @Override
    public void completar(int id) {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_COMPLETAR)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("El contrato no existe o ya estaba completado.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al completar el contrato: " + e.getMessage(), e);
        }
    }

    // Convierte la fila actual en la subclase que indica la columna "tipo".
    private Contrato crearDesdeFila(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        String tipo = rs.getString("tipo");
        int unidades = rs.getInt("unidades");
        int recompensaBase = rs.getInt("recompensa_base");
        boolean completado = rs.getBoolean("completado");

        if (ContratoRecoleccion.TIPO.equals(tipo)) {
            return new ContratoRecoleccion(id, codigo, descripcion, unidades, recompensaBase, completado);
        }
        if (ContratoConstruccion.TIPO.equals(tipo)) {
            return new ContratoConstruccion(id, codigo, descripcion, unidades, recompensaBase, completado);
        }
        throw new PersistenciaException("Tipo de contrato desconocido: " + tipo);
    }
}
