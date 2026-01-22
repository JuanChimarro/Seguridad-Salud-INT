package proyectoDeAula.MODELO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DAOExtintor {

    private conexionBD conecta;

    public DAOExtintor(String url, String user, String pass) throws SQLException {
        conecta = new conexionBD(url, user, pass);
    }

    // 1. GUARDAR (INSERTAR o ACTUALIZAR)
    public boolean guardar(Extintor e) throws SQLException {
        boolean resultado = false;
        
        // UPDATE
        if (e.getIdExtintor() > 0) {
            String sql = "UPDATE extintor SET IDUSUARIO=?, NROEXTINTOR=?, CAPACIDADLBS=?, CODIGOINVENTARIO=?, FECHARECARGAACTUAL=?, FECHAPROXIMARECARGA=?, UBICACIONAULA=?, PRESION=?, SELLO=?, MANOMETRO=?, CILINDRO=?, MANIJA=?, MANGUERA=?, PINTURA=?, FECHARECEPCION=?, NOMBRECUSTORIO=? WHERE IDEXTINTOR=?";
            
            conecta.connection();
            try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
                ps.setInt(1, e.getIdUsuario());
                ps.setInt(2, e.getNroExtintor());
                ps.setInt(3, e.getCapacidadLbs());
                ps.setString(4, e.getCodigoInventario());
                ps.setDate(5, e.getFechaRecargaActual());
                ps.setDate(6, e.getFechaProximaRecarga());
                ps.setString(7, e.getUbicacionAula());
                ps.setString(8, e.getPresion());
                ps.setString(9, e.getSello());
                ps.setString(10, e.getManometro());
                ps.setString(11, e.getCilindro());
                ps.setString(12, e.getManija());
                ps.setString(13, e.getManguera());
                ps.setString(14, e.getPintura());
                ps.setDate(15, e.getFechaRecepcion());
                ps.setString(16, e.getNombreCustodio());
                ps.setInt(17, e.getIdExtintor());
                resultado = ps.executeUpdate() > 0;
            } finally { conecta.disconnect(); }

        // INSERT
        } else {
            String sql = "INSERT INTO extintor (IDUSUARIO, NROEXTINTOR, CAPACIDADLBS, CODIGOINVENTARIO, FECHARECARGAACTUAL, FECHAPROXIMARECARGA, UBICACIONAULA, PRESION, SELLO, MANOMETRO, CILINDRO, MANIJA, MANGUERA, PINTURA, FECHARECEPCION, NOMBRECUSTORIO) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            
            conecta.connection();
            try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
                ps.setInt(1, e.getIdUsuario());
                ps.setInt(2, e.getNroExtintor());
                ps.setInt(3, e.getCapacidadLbs());
                ps.setString(4, e.getCodigoInventario());
                ps.setDate(5, e.getFechaRecargaActual());
                ps.setDate(6, e.getFechaProximaRecarga());
                ps.setString(7, e.getUbicacionAula());
                ps.setString(8, e.getPresion());
                ps.setString(9, e.getSello());
                ps.setString(10, e.getManometro());
                ps.setString(11, e.getCilindro());
                ps.setString(12, e.getManija());
                ps.setString(13, e.getManguera());
                ps.setString(14, e.getPintura());
                ps.setDate(15, e.getFechaRecepcion());
                ps.setString(16, e.getNombreCustodio());
                resultado = ps.executeUpdate() > 0;
            } finally { conecta.disconnect(); }
        }
        return resultado;
    }

    // 2. LISTAR
    public List<Extintor> listar() throws SQLException {
        List<Extintor> lista = new ArrayList<>();
        String sql = "SELECT * FROM extintor ORDER BY IDEXTINTOR DESC";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(cargarObjetoExtintor(rs));
        } finally { conecta.disconnect(); }
        return lista;
    }

    // 3. ELIMINAR
    public boolean eliminar(int idExtintor) throws SQLException {
        String sql = "DELETE FROM extintor WHERE IDEXTINTOR=?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, idExtintor);
            return ps.executeUpdate() > 0;
        } finally { conecta.disconnect(); }
    }

    // 4. OBTENER POR ID
// EN DAOExtintor.java

// 4. OBTENER POR ID (CORREGIDO)
public Extintor obtenerPorId(int id) {
    Extintor e = null;
    String sql = "SELECT * FROM extintor WHERE IDEXTINTOR = ?";
    
    try {
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    e = cargarObjetoExtintor(rs);
                }
            }
        }
    } catch (SQLException ex) {
        ex.printStackTrace();
    } finally {
        // --- AQUÍ ESTÁ EL CAMBIO ---
        try {
            conecta.disconnect();
        } catch (SQLException ex) {
            ex.printStackTrace(); // O ignorarlo si solo es cierre de conexión
        }
    }
    return e;
}    // 5. BUSCAR
    public List<Extintor> buscarPorCriterio(String criterio) throws SQLException {
        List<Extintor> lista = new ArrayList<>();
        String sql = "SELECT * FROM extintor WHERE CODIGOINVENTARIO LIKE ? OR UBICACIONAULA LIKE ? OR NOMBRECUSTORIO LIKE ? OR NROEXTINTOR LIKE ?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            String busqueda = "%" + criterio + "%";
            for(int i=1; i<=4; i++) ps.setString(i, busqueda);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(cargarObjetoExtintor(rs));
            }
        } finally { conecta.disconnect(); }
        return lista;
    }

    private Extintor cargarObjetoExtintor(ResultSet rs) throws SQLException {
        Extintor e = new Extintor();
        e.setIdExtintor(rs.getInt("IDEXTINTOR"));
        e.setIdUsuario(rs.getInt("IDUSUARIO"));
        e.setNroExtintor(rs.getInt("NROEXTINTOR"));
        e.setCapacidadLbs(rs.getInt("CAPACIDADLBS"));
        e.setCodigoInventario(rs.getString("CODIGOINVENTARIO"));
        e.setFechaRecargaActual(rs.getDate("FECHARECARGAACTUAL"));
        e.setFechaProximaRecarga(rs.getDate("FECHAPROXIMARECARGA"));
        e.setUbicacionAula(rs.getString("UBICACIONAULA"));
        e.setPresion(rs.getString("PRESION"));
        e.setSello(rs.getString("SELLO"));
        e.setManometro(rs.getString("MANOMETRO"));
        e.setCilindro(rs.getString("CILINDRO"));
        e.setManija(rs.getString("MANIJA"));
        e.setManguera(rs.getString("MANGUERA"));
        e.setPintura(rs.getString("PINTURA"));
        e.setFechaRecepcion(rs.getDate("FECHARECEPCION"));
        e.setNombreCustodio(rs.getString("NOMBRECUSTORIO")); 
        return e;
    }
}