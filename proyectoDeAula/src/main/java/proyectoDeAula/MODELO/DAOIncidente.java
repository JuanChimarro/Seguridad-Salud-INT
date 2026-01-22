package proyectoDeAula.MODELO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DAOIncidente {

    private conexionBD conecta;

    public DAOIncidente(String url, String user, String pass) throws SQLException {
        conecta = new conexionBD(url, user, pass);
    }

    // LISTAR TODO
    public List<Incidente> listar() throws SQLException {
        List<Incidente> lista = new ArrayList<>();
        String sql = "SELECT * FROM incidente ORDER BY IDINCIDENTE DESC";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(cargarIncidente(rs));
            }
        } finally { conecta.disconnect(); }
        return lista;
    }

    // ACTUALIZAR INCIDENTE (INCLUYENDO FK USUARIO)
    public boolean actualizarIncidente(Incidente inc) throws SQLException {
        String sql = "UPDATE incidente SET IDUSUARIO=?, TIPOINCIDENTE=?, FECHAINCIDENTE=?, HORAINCIDENTE=?, LUGARINCIDENTE=?, "
                   + "ACTIVIDADREALIZADA=?, DESCRIPINSIDENTE=?, HUBOTESTIGOS=?, NOMBRETESTIGO=?, HUBOLESIONES=?, "
                   + "PARTECUERPOAFEC=?, REQUIRIOATENCIONMEDICA=?, DESCRIPATENCION=?, FACTORESCONTRIBUYENTES=?, "
                   + "PUDOEVITAR=?, CAUSAPRINCIPAL=?, MEDIDASRECOMEND=?, REPORTOCORDINA=?, NOMBRECORDI=?, CARGO=? "
                   + "WHERE IDINCIDENTE=?";
        
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, inc.getIdUsuario()); // NUEVO FK
            ps.setString(2, inc.getTipoIncidente());
            ps.setDate(3, inc.getFecha());
            ps.setTime(4, inc.getHora());
            ps.setString(5, inc.getLugar());
            ps.setString(6, inc.getActividadRealizada());
            ps.setString(7, inc.getDescripcion());
            ps.setString(8, inc.getHuboTestigos());
            ps.setString(9, inc.getNombreTestigo());
            ps.setString(10, inc.getHuboLesiones());
            ps.setString(11, inc.getParteCuerpoAfec());
            ps.setString(12, inc.getRequirioAtencion());
            ps.setString(13, inc.getDescripAtencion());
            ps.setString(14, inc.getFactoresContribuyentes());
            ps.setString(15, inc.getPudoEvitar());
            ps.setString(16, inc.getCausaPrincipal());
            ps.setString(17, inc.getMedidas());
            ps.setString(18, inc.getReportoCoordina());
            ps.setString(19, inc.getNombreCoordinador());
            ps.setString(20, inc.getCargo());
            ps.setInt(21, inc.getIdIncidente());
            return ps.executeUpdate() > 0;
        } finally { conecta.disconnect(); }
    }

    // NUEVO MÉTODO PARA MOVER EVIDENCIA (CAMBIAR PADRE)
    public boolean actualizarDatosEvidencia(int idEvidencia, String nombre, int idIncidenteDestino) throws SQLException {
        String sql = "UPDATE evidencia SET NOMBREARCHIVO=?, IDINCIDENTE=? WHERE IDEVIDENCIA=?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, idIncidenteDestino); // FK NUEVA
            ps.setInt(3, idEvidencia);
            return ps.executeUpdate() > 0;
        } finally { conecta.disconnect(); }
    }

    // REGISTRAR COMPLETO
    public boolean registrarIncidenteCompleto(users u, String cargo, Incidente inc, List<Evidencia> evidencias) throws SQLException {
        boolean exito = false;
        String sqlInc = "INSERT INTO incidente (IDUSUARIO, TIPOINCIDENTE, FECHAINCIDENTE, HORAINCIDENTE, LUGARINCIDENTE, ACTIVIDADREALIZADA, DESCRIPINSIDENTE, HUBOTESTIGOS, NOMBRETESTIGO, HUBOLESIONES, PARTECUERPOAFEC, REQUIRIOATENCIONMEDICA, DESCRIPATENCION, FACTORESCONTRIBUYENTES, PUDOEVITAR, CAUSAPRINCIPAL, MEDIDASRECOMEND, REPORTOCORDINA, NOMBRECORDI, CARGO) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        String sqlEvi = "INSERT INTO evidencia (IDINCIDENTE, NOMBREARCHIVO, RUTAARCHIVO, TIPOARCHIVO) VALUES (?,?,?,?)";

        conecta.connection();
        Connection conn = conecta.getjdbcConnection();
        try {
            conn.setAutoCommit(false);
            int idGenerado = 0;
            try(PreparedStatement ps = conn.prepareStatement(sqlInc, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, u.getIdUsuario());
                ps.setString(2, inc.getTipoIncidente());
                ps.setDate(3, inc.getFecha());
                ps.setTime(4, inc.getHora());
                ps.setString(5, inc.getLugar());
                ps.setString(6, inc.getActividadRealizada());
                ps.setString(7, inc.getDescripcion());
                ps.setString(8, inc.getHuboTestigos());
                ps.setString(9, inc.getNombreTestigo());
                ps.setString(10, inc.getHuboLesiones());
                ps.setString(11, inc.getParteCuerpoAfec());
                ps.setString(12, inc.getRequirioAtencion());
                ps.setString(13, inc.getDescripAtencion());
                ps.setString(14, inc.getFactoresContribuyentes());
                ps.setString(15, inc.getPudoEvitar());
                ps.setString(16, inc.getCausaPrincipal());
                ps.setString(17, inc.getMedidas());
                ps.setString(18, inc.getReportoCoordina());
                ps.setString(19, inc.getNombreCoordinador());
                ps.setString(20, cargo);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if(rs.next()) idGenerado = rs.getInt(1);
            }

            if(evidencias != null) {
                try(PreparedStatement ps = conn.prepareStatement(sqlEvi)) {
                    for(Evidencia e : evidencias) {
                        ps.setInt(1, idGenerado);
                        ps.setString(2, e.getNombreArchivo());
                        ps.setString(3, e.getRutaArchivo());
                        ps.setString(4, e.getTipoArchivo());
                        ps.executeUpdate();
                    }
                }
            }
            conn.commit();
            exito = true;
        } catch(SQLException e) {
            if(conn!=null) conn.rollback();
            throw e;
        } finally {
            if(conn!=null) conn.setAutoCommit(true);
            conecta.disconnect();
        }
        return exito;
    }

    public boolean agregarEvidencia(int idIncidente, String nombre, String ruta, String tipo) throws SQLException {
        String sql = "INSERT INTO evidencia (IDINCIDENTE, NOMBREARCHIVO, RUTAARCHIVO, TIPOARCHIVO) VALUES (?, ?, ?, ?)";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, idIncidente);
            ps.setString(2, nombre);
            ps.setString(3, ruta);
            ps.setString(4, tipo);
            return ps.executeUpdate() > 0;
        } finally { conecta.disconnect(); }
    }

    public boolean eliminarEvidencia(int idEvidencia) throws SQLException {
        String sql = "DELETE FROM evidencia WHERE IDEVIDENCIA=?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, idEvidencia);
            return ps.executeUpdate() > 0;
        } finally { conecta.disconnect(); }
    }

    public boolean eliminar(int id) throws SQLException {
        conecta.connection();
        Connection conn = conecta.getjdbcConnection();
        boolean exito = false;
        try {
            conn.setAutoCommit(false);
            try(PreparedStatement ps = conn.prepareStatement("DELETE FROM evidencia WHERE IDINCIDENTE=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try(PreparedStatement ps = conn.prepareStatement("DELETE FROM incidente WHERE IDINCIDENTE=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            conn.commit();
            exito = true;
        } catch(SQLException e) {
            if(conn!=null) conn.rollback();
            throw e;
        } finally {
            if(conn!=null) conn.setAutoCommit(true);
            conecta.disconnect();
        }
        return exito;
    }

    public Incidente obtenerPorId(int id) throws SQLException {
        Incidente i = null;
        String sql = "SELECT * FROM incidente WHERE IDINCIDENTE=?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try(ResultSet rs = ps.executeQuery()) {
                if(rs.next()) i = cargarIncidente(rs);
            }
        } finally { conecta.disconnect(); }
        return i;
    }

    public List<Evidencia> obtenerEvidenciasPorIncidente(int id) throws SQLException {
        List<Evidencia> lista = new ArrayList<>();
        String sql = "SELECT * FROM evidencia WHERE IDINCIDENTE=?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try(ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    Evidencia e = new Evidencia();
                    e.setIdEvidencia(rs.getInt("IDEVIDENCIA"));
                    e.setIdIncidente(rs.getInt("IDINCIDENTE"));
                    e.setNombreArchivo(rs.getString("NOMBREARCHIVO"));
                    e.setRutaArchivo(rs.getString("RUTAARCHIVO"));
                    e.setTipoArchivo(rs.getString("TIPOARCHIVO"));
                    lista.add(e);
                }
            }
        } finally { conecta.disconnect(); }
        return lista;
    }
    
    // MÉTODO DE BÚSQUEDA
    public List<Incidente> buscarPorCriterio(String criterio) throws SQLException {
        List<Incidente> lista = new ArrayList<>();
        String sql = "SELECT * FROM incidente WHERE TIPOINCIDENTE LIKE ? OR LUGARINCIDENTE LIKE ? OR NOMBRECORDI LIKE ?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            String s = "%" + criterio + "%";
            ps.setString(1, s); ps.setString(2, s); ps.setString(3, s);
            try(ResultSet rs = ps.executeQuery()) {
                while(rs.next()) lista.add(cargarIncidente(rs));
            }
        } finally { conecta.disconnect(); }
        return lista;
    }

    private Incidente cargarIncidente(ResultSet rs) throws SQLException {
        Incidente i = new Incidente();
        i.setIdIncidente(rs.getInt("IDINCIDENTE"));
        i.setIdUsuario(rs.getInt("IDUSUARIO")); // CARGAR ID USUARIO
        i.setTipoIncidente(rs.getString("TIPOINCIDENTE"));
        i.setFecha(rs.getDate("FECHAINCIDENTE"));
        i.setHora(rs.getTime("HORAINCIDENTE"));
        i.setLugar(rs.getString("LUGARINCIDENTE"));
        i.setActividadRealizada(rs.getString("ACTIVIDADREALIZADA"));
        i.setDescripcion(rs.getString("DESCRIPINSIDENTE"));
        i.setHuboTestigos(rs.getString("HUBOTESTIGOS"));
        i.setNombreTestigo(rs.getString("NOMBRETESTIGO"));
        i.setHuboLesiones(rs.getString("HUBOLESIONES"));
        i.setParteCuerpoAfec(rs.getString("PARTECUERPOAFEC"));
        i.setRequirioAtencion(rs.getString("REQUIRIOATENCIONMEDICA"));
        i.setDescripAtencion(rs.getString("DESCRIPATENCION"));
        i.setFactoresContribuyentes(rs.getString("FACTORESCONTRIBUYENTES"));
        i.setPudoEvitar(rs.getString("PUDOEVITAR"));
        i.setCausaPrincipal(rs.getString("CAUSAPRINCIPAL"));
        i.setMedidas(rs.getString("MEDIDASRECOMEND"));
        i.setReportoCoordina(rs.getString("REPORTOCORDINA"));
        i.setNombreCoordinador(rs.getString("NOMBRECORDI"));
        i.setCargo(rs.getString("CARGO"));
        return i;
    }
    // UPDATE EVIDENCE FILE DETAILS (REPLACE FILE)
    public boolean reemplazarArchivoEvidencia(int idEvidencia, String nuevoNombre, String nuevaRuta, String nuevoTipo) throws SQLException {
        String sql = "UPDATE evidencia SET NOMBREARCHIVO=?, RUTAARCHIVO=?, TIPOARCHIVO=? WHERE IDEVIDENCIA=?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setString(1, nuevoNombre);
            ps.setString(2, nuevaRuta);
            ps.setString(3, nuevoTipo);
            ps.setInt(4, idEvidencia);
            return ps.executeUpdate() > 0;
        } finally {
            conecta.disconnect();
        }
    }
    // 2. MOVER EVIDENCIA (Solo actualiza el ID del padre)
    public boolean moverEvidencia(int idEvidencia, int idNuevoIncidente) throws SQLException {
        String sql = "UPDATE evidencia SET IDINCIDENTE=? WHERE IDEVIDENCIA=?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, idNuevoIncidente);
            ps.setInt(2, idEvidencia);
            return ps.executeUpdate() > 0;
        } finally {
            conecta.disconnect();
        }
    }
}