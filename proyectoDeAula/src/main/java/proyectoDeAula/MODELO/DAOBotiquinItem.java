package proyectoDeAula.MODELO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DAOBotiquinItem {

    private conexionBD conecta;

    public DAOBotiquinItem(String url, String user, String pass) throws SQLException {
        conecta = new conexionBD(url, user, pass);
    }

    // =================================================
    // 1. GUARDAR (INSERTAR o ACTUALIZAR)
    // =================================================
    public boolean guardar(BotiquinItem item) throws SQLException {

        boolean resultado;

        if (item.getIdBotiquinItem() > 0) {
            // ============ UPDATE ============
            String sql = "UPDATE botiquinitem SET "
                    + "INSUMO_MEDICO=?, "
                    + "PRESENTACION=?, "
                    + "CANTIDAD_REQUERIDA=? "
                    + "WHERE ID_BOTIQUIN_ITEM=?";

            conecta.connection();
            try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {

                ps.setString(1, item.getInsumoMedico());
                ps.setString(2, item.getPresentacion());
                ps.setInt(3, item.getCantidadRequerida());
                ps.setInt(4, item.getIdBotiquinItem());

                resultado = ps.executeUpdate() > 0;
            } finally {
                conecta.disconnect();
            }

        } else {
            // ============ INSERT ============
            String sql = "INSERT INTO botiquinitem "
                    + "(INSUMO_MEDICO, PRESENTACION, CANTIDAD_REQUERIDA) "
                    + "VALUES (?,?,?)";

            conecta.connection();
            try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {

                ps.setString(1, item.getInsumoMedico());
                ps.setString(2, item.getPresentacion());
                ps.setInt(3, item.getCantidadRequerida());

                resultado = ps.executeUpdate() > 0;
            } finally {
                conecta.disconnect();
            }
        }

        return resultado;
    }

    // =================================================
    // 2. LISTAR
    // =================================================
    public List<BotiquinItem> listar() throws SQLException {
        List<BotiquinItem> lista = new ArrayList<>();
        String sql = "SELECT * FROM botiquinitem ORDER BY INSUMO_MEDICO";

        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(cargarObjeto(rs));
            }
        } finally {
            conecta.disconnect();
        }
        return lista;
    }

    // =================================================
    // 3. OBTENER POR ID
    // =================================================
    public BotiquinItem obtenerPorId(int id) throws SQLException {
        BotiquinItem item = null;
        String sql = "SELECT * FROM botiquinitem WHERE ID_BOTIQUIN_ITEM=?";

        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    item = cargarObjeto(rs);
                }
            }
        } finally {
            conecta.disconnect();
        }
        return item;
    }

    // =================================================
    // 4. ELIMINAR
    // =================================================
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM botiquinitem WHERE ID_BOTIQUIN_ITEM=?";

        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } finally {
            conecta.disconnect();
        }
    }

    // =================================================
    // MÉTODO AUXILIAR
    // =================================================
    private BotiquinItem cargarObjeto(ResultSet rs) throws SQLException {
        BotiquinItem item = new BotiquinItem();
        item.setIdBotiquinItem(rs.getInt("ID_BOTIQUIN_ITEM"));
        item.setInsumoMedico(rs.getString("INSUMO_MEDICO"));
        item.setPresentacion(rs.getString("PRESENTACION"));
        item.setCantidadRequerida(rs.getInt("CANTIDAD_REQUERIDA"));
        return item;
    }
}
