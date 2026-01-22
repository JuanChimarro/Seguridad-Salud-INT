package proyectoDeAula.MODELO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DAOBotiquin {

    private conexionBD conecta;

    public DAOBotiquin(String url, String user, String pass) throws SQLException {
        conecta = new conexionBD(url, user, pass);
    }

    // 1. LISTAR CATÁLOGO
    public List<BotiquinItem> listarCatalogo() throws SQLException {
        List<BotiquinItem> lista = new ArrayList<>();
        String sql = "SELECT * FROM botiquinitem ORDER BY IDBOTIQUINITEM ASC";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BotiquinItem item = new BotiquinItem();
                item.setIdBotiquinItem(rs.getInt("IDBOTIQUINITEM"));
                item.setInsumoMedico(rs.getString("INSUMOMEDICO"));
                item.setPresentacion(rs.getString("PRESENTACIONINSUMO"));
                item.setCantidadRequerida(rs.getInt("CANTIDADREQUERIDAINSUMO"));
                lista.add(item);
            }
        } finally { conecta.disconnect(); }
        return lista;
    }

    // 2. REGISTRAR COMPLETO (INSERT)
    public boolean registrarCompleto(BotiquinRegistro reg, List<BotiquinDetalle> detalles, List<BotiquinArchivo> archivos) throws SQLException {
        boolean exito = false;
        String sqlCab = "INSERT INTO botiquinregsitro (IDUSUARIO, CURSOPARALELO, AULA, CODIGOBOTIQUIN, RESIBETUTOR) VALUES (?, ?, ?, ?, ?)";
        String sqlDet = "INSERT INTO botiquindetalle (IDBOTIQUINITEM, IDBORIQUINREGISTRO, CANTIDADADQUIRIDA, COMUMOREALIZADO, SALDOINVENTARIO, FECHAEXPIRACION) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlArc = "INSERT INTO botiquinarchivo (IDBORIQUINREGISTRO, NOMBREARCHIVO, RUTAARCHIVO, TIPOARCHIVO) VALUES (?, ?, ?, ?)";

        conecta.connection();
        Connection conn = conecta.getjdbcConnection();

        try {
            conn.setAutoCommit(false);
            
            int idGenerado = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlCab, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, reg.getIdUsuario());
                ps.setString(2, reg.getCursoParalelo());
                ps.setInt(3, reg.getAula());
                ps.setString(4, reg.getCodigoBotiquin());
                ps.setString(5, reg.getRecibeTutor());
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) idGenerado = rs.getInt(1);
            }

            if(detalles != null) {
                try (PreparedStatement ps = conn.prepareStatement(sqlDet)) {
                    for (BotiquinDetalle d : detalles) {
                        ps.setInt(1, d.getIdBotiquinItem());
                        ps.setInt(2, idGenerado);
                        ps.setInt(3, d.getCantidadAdquirida());
                        ps.setInt(4, d.getConsumo());
                        ps.setInt(5, d.getSaldo());
                        ps.setDate(6, d.getFechaExpiracion());
                        ps.executeUpdate();
                    }
                }
            }

            if(archivos != null) {
                try (PreparedStatement ps = conn.prepareStatement(sqlArc)) {
                    for (BotiquinArchivo a : archivos) {
                        ps.setInt(1, idGenerado);
                        ps.setString(2, a.getNombreArchivo());
                        ps.setString(3, a.getRutaArchivo());
                        ps.setString(4, a.getTipoArchivo());
                        ps.executeUpdate();
                    }
                }
            }

            conn.commit();
            exito = true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.setAutoCommit(true);
            conecta.disconnect();
        }
        return exito;
    }

    // 3. ACTUALIZAR COMPLETO (MODIFICADO: Estrategia Limpiar y Re-insertar)
    public boolean actualizarRegistroCompleto(BotiquinRegistro reg, List<BotiquinDetalle> detalles, List<BotiquinArchivo> nuevosArchivos, List<BotiquinArchivo> archivosEditados) throws SQLException {
        boolean exito = false;
        
        // 1. Actualizar datos de cabecera (Aula, Curso, etc.)
        String sqlUpdCab = "UPDATE botiquinregsitro SET IDUSUARIO=?, CURSOPARALELO=?, AULA=?, CODIGOBOTIQUIN=?, RESIBETUTOR=? WHERE IDBORIQUINREGISTRO=?";
        
        // 2. BORRAR todos los detalles actuales de este registro (Limpieza)
        String sqlDelDet = "DELETE FROM botiquindetalle WHERE IDBORIQUINREGISTRO=?";
        
        // 3. INSERTAR la lista de detalles que viene de la pantalla (sean nuevos o viejos)
        String sqlInsDet = "INSERT INTO botiquindetalle (IDBOTIQUINITEM, IDBORIQUINREGISTRO, CANTIDADADQUIRIDA, COMUMOREALIZADO, SALDOINVENTARIO, FECHAEXPIRACION) VALUES (?, ?, ?, ?, ?, ?)";
        
        // Consultas de archivos (se mantienen igual)
        String sqlInsArc = "INSERT INTO botiquinarchivo (IDBORIQUINREGISTRO, NOMBREARCHIVO, RUTAARCHIVO, TIPOARCHIVO) VALUES (?, ?, ?, ?)";
        String sqlUpdArc = "UPDATE botiquinarchivo SET IDBORIQUINREGISTRO=?, NOMBREARCHIVO=?, RUTAARCHIVO=?, TIPOARCHIVO=? WHERE IDBOTIQUINARCHIVO=?";

        conecta.connection();
        Connection conn = conecta.getjdbcConnection();

        try {
            conn.setAutoCommit(false); 

            // --- A. Actualizar Cabecera ---
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdCab)) {
                ps.setInt(1, reg.getIdUsuario());
                ps.setString(2, reg.getCursoParalelo());
                ps.setInt(3, reg.getAula());
                ps.setString(4, reg.getCodigoBotiquin());
                ps.setString(5, reg.getRecibeTutor());
                ps.setInt(6, reg.getIdBotiquinRegistro());
                ps.executeUpdate();
            }

            // --- B. Gestión de Detalles (Borrón y Cuenta Nueva) ---
            
            // 1. Eliminamos lo viejo para evitar duplicados o errores de FK
            try (PreparedStatement ps = conn.prepareStatement(sqlDelDet)) {
                ps.setInt(1, reg.getIdBotiquinRegistro());
                ps.executeUpdate();
            }
            
            // 2. Insertamos la lista nueva. Aquí es donde se "mueve" o asigna el FK idbotiquinregistro
            if (detalles != null && !detalles.isEmpty()) {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsDet)) {
                    for (BotiquinDetalle d : detalles) {
                        ps.setInt(1, d.getIdBotiquinItem()); // ID del insumo seleccionado
                        ps.setInt(2, reg.getIdBotiquinRegistro()); // FK del registro actual
                        ps.setInt(3, d.getCantidadAdquirida());
                        ps.setInt(4, d.getConsumo());
                        ps.setInt(5, d.getSaldo());
                        ps.setDate(6, d.getFechaExpiracion());
                        ps.executeUpdate();
                    }
                }
            }

            // --- C. Archivos Nuevos ---
            if (nuevosArchivos != null) {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsArc)) {
                    for (BotiquinArchivo a : nuevosArchivos) {
                        ps.setInt(1, reg.getIdBotiquinRegistro());
                        ps.setString(2, a.getNombreArchivo());
                        ps.setString(3, a.getRutaArchivo());
                        ps.setString(4, a.getTipoArchivo());
                        ps.executeUpdate();
                    }
                }
            }
            
            // --- D. Archivos Editados (Mover) ---
            if (archivosEditados != null) {
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdArc)) {
                    for (BotiquinArchivo a : archivosEditados) {
                        ps.setInt(1, a.getIdRegistroDestino()); 
                        ps.setString(2, a.getNombreArchivo());
                        ps.setString(3, a.getRutaArchivo());
                        ps.setString(4, a.getTipoArchivo());
                        ps.setInt(5, a.getIdBotiquinArchivo());
                        ps.executeUpdate();
                    }
                }
            }

            conn.commit();
            exito = true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.setAutoCommit(true);
            conecta.disconnect();
        }
        return exito;
    }




    // 4. ELIMINAR COMPLETO    
    public boolean eliminarRegistroCompleto(int idRegistro) throws SQLException {
        boolean exito = false;
        conecta.connection();
        Connection conn = conecta.getjdbcConnection();
        try {
            conn.setAutoCommit(false);
            try(PreparedStatement ps = conn.prepareStatement("DELETE FROM botiquinarchivo WHERE IDBORIQUINREGISTRO=?")) { ps.setInt(1, idRegistro); ps.executeUpdate(); }
            try(PreparedStatement ps = conn.prepareStatement("DELETE FROM botiquindetalle WHERE IDBORIQUINREGISTRO=?")) { ps.setInt(1, idRegistro); ps.executeUpdate(); }
            try(PreparedStatement ps = conn.prepareStatement("DELETE FROM botiquinregsitro WHERE IDBORIQUINREGISTRO=?")) { ps.setInt(1, idRegistro); ps.executeUpdate(); }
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
    
    // 5. ELIMINAR ARCHIVO INDIVIDUAL
    public boolean eliminarArchivo(int idArchivo) throws SQLException {
        String sql = "DELETE FROM botiquinarchivo WHERE IDBOTIQUINARCHIVO = ?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, idArchivo);
            return ps.executeUpdate() > 0;
        } finally { conecta.disconnect(); }
    }

    // 6. BUSCAR REGISTROS (Para listas y reportes)
    public List<BotiquinRegistro> buscarRegistros(String criterio) throws SQLException {
        List<BotiquinRegistro> lista = new ArrayList<>();
        String sql = "SELECT r.*, u.NOMBREAPELLIDO FROM botiquinregsitro r JOIN usuarios u ON r.IDUSUARIO = u.IDUSUARIO WHERE r.CURSOPARALELO LIKE ? OR r.CODIGOBOTIQUIN LIKE ? OR u.NOMBREAPELLIDO LIKE ?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            String s = "%" + criterio + "%";
            ps.setString(1, s); ps.setString(2, s); ps.setString(3, s);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapResultSetToRegistro(rs));
            }
        } finally { conecta.disconnect(); }
        return lista;
    }

    // 7. OBTENER POR ID (Para editar)
    public BotiquinRegistro obtenerRegistroPorId(int id) throws SQLException {
        BotiquinRegistro reg = null;
        String sql = "SELECT r.*, u.NOMBREAPELLIDO FROM botiquinregsitro r JOIN usuarios u ON r.IDUSUARIO = u.IDUSUARIO WHERE r.IDBORIQUINREGISTRO = ?";
        String sqlArch = "SELECT * FROM botiquinarchivo WHERE IDBORIQUINREGISTRO = ?";
        conecta.connection();
        Connection conn = conecta.getjdbcConnection();
        try {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) reg = mapResultSetToRegistro(rs);
                }
            }
            if (reg != null) {
                try (PreparedStatement ps = conn.prepareStatement(sqlArch)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        while(rs.next()) {
                            BotiquinArchivo arch = new BotiquinArchivo();
                            arch.setIdBotiquinArchivo(rs.getInt("IDBOTIQUINARCHIVO"));
                            arch.setNombreArchivo(rs.getString("NOMBREARCHIVO"));
                            arch.setRutaArchivo(rs.getString("RUTAARCHIVO"));
                            arch.setTipoArchivo(rs.getString("TIPOARCHIVO"));
                            reg.agregarArchivo(arch);
                        }
                    }
                }
            }
        } finally { conecta.disconnect(); }
        return reg;
    }

    // 8. LISTAR DETALLES (Insumos de un registro)
 // 8. LISTAR DETALLES (MODIFICADO: Trae el ID único de la fila)
    public List<BotiquinDetalle> listarDetallePorRegistro(int idRegistro) throws SQLException {
        List<BotiquinDetalle> lista = new ArrayList<>();
        // 1. Agregamos 'd.IDBOTIQUINDETALLE' a la consulta SQL
        String sql = "SELECT d.IDBOTIQUINDETALLE, d.IDBOTIQUINITEM, d.IDBORIQUINREGISTRO, d.CANTIDADADQUIRIDA, d.COMUMOREALIZADO, d.SALDOINVENTARIO, d.FECHAEXPIRACION, i.INSUMOMEDICO, i.PRESENTACIONINSUMO, i.CANTIDADREQUERIDAINSUMO FROM botiquindetalle d JOIN botiquinitem i ON d.IDBOTIQUINITEM = i.IDBOTIQUINITEM WHERE d.IDBORIQUINREGISTRO = ?";
        
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, idRegistro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BotiquinDetalle det = new BotiquinDetalle();
                    
                    // 2. Guardamos ese ID en el objeto (¡Esto es lo nuevo!)
                    det.setIdBotiquinDetalle(rs.getInt("IDBOTIQUINDETALLE"));
                    
                    det.setIdBotiquinItem(rs.getInt("IDBOTIQUINITEM"));
                    det.setIdBotiquinRegistro(rs.getInt("IDBORIQUINREGISTRO"));
                    det.setCantidadAdquirida(rs.getInt("CANTIDADADQUIRIDA"));
                    det.setConsumo(rs.getInt("COMUMOREALIZADO"));
                    det.setSaldo(rs.getInt("SALDOINVENTARIO"));
                    det.setFechaExpiracion(rs.getDate("FECHAEXPIRACION"));
                    det.setNombreItem(rs.getString("INSUMOMEDICO"));
                    det.setPresentacion(rs.getString("PRESENTACIONINSUMO"));
                    lista.add(det);
                }
            }
        } finally { conecta.disconnect(); }
        return lista;
    }

    private BotiquinRegistro mapResultSetToRegistro(ResultSet rs) throws SQLException {
        BotiquinRegistro reg = new BotiquinRegistro();
        reg.setIdBotiquinRegistro(rs.getInt("IDBORIQUINREGISTRO"));
        reg.setIdUsuario(rs.getInt("IDUSUARIO"));
        reg.setNombreUsuario(rs.getString("NOMBREAPELLIDO"));
        reg.setCursoParalelo(rs.getString("CURSOPARALELO"));
        reg.setAula(rs.getInt("AULA"));
        reg.setCodigoBotiquin(rs.getString("CODIGOBOTIQUIN"));
        reg.setRecibeTutor(rs.getString("RESIBETUTOR"));
        return reg;
    }
    // AGREGAR ESTO EN DAOBotiquin.java

// 9. INSERTAR NUEVO ÍTEM EN EL CATÁLOGO (Para el Modal)
public boolean insertarItemCatalogo(BotiquinItem item) throws SQLException {
    boolean exito = false;
    // Asumo que IDBOTIQUINITEM es autoincremental en tu BD MySQL.
    String sql = "INSERT INTO botiquinitem (INSUMOMEDICO, PRESENTACIONINSUMO, CANTIDADREQUERIDAINSUMO) VALUES (?, ?, ?)";
    
    conecta.connection();
    try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
        ps.setString(1, item.getInsumoMedico());
        ps.setString(2, item.getPresentacion());
        ps.setInt(3, item.getCantidadRequerida());
        
        int filas = ps.executeUpdate();
        exito = (filas > 0);
    } finally {
        conecta.disconnect();
    }
    return exito;
}
// AGREGAR EN DAOBotiquin.java

    // 10. ELIMINAR ÍTEM DEL CATÁLOGO (Nuevo)
    public boolean eliminarItemCatalogo(int idItem) throws SQLException {
        String sql = "DELETE FROM botiquinitem WHERE IDBOTIQUINITEM = ?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, idItem);
            return ps.executeUpdate() > 0;
        } finally {
            conecta.disconnect();
        }
    }

    // 11. ACTUALIZAR ÍTEM DEL CATÁLOGO (Para el botón Guardar en modo edición)
    public boolean actualizarItemCatalogo(BotiquinItem item) throws SQLException {
        String sql = "UPDATE botiquinitem SET INSUMOMEDICO=?, PRESENTACIONINSUMO=?, CANTIDADREQUERIDAINSUMO=? WHERE IDBOTIQUINITEM=?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setString(1, item.getInsumoMedico());
            ps.setString(2, item.getPresentacion());
            ps.setInt(3, item.getCantidadRequerida());
            ps.setInt(4, item.getIdBotiquinItem());
            return ps.executeUpdate() > 0;
        } finally {
            conecta.disconnect();
        }
    }
   public boolean reemplazarArchivoBotiquin(int idArchivo, String nuevoNombre, String nuevaRuta, String nuevoTipo) throws SQLException {
        String sql = "UPDATE botiquinarchivo SET NOMBREARCHIVO=?, RUTAARCHIVO=?, TIPOARCHIVO=? WHERE IDBOTIQUINARCHIVO=?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setString(1, nuevoNombre);
            ps.setString(2, nuevaRuta);
            ps.setString(3, nuevoTipo);
            ps.setInt(4, idArchivo);
            return ps.executeUpdate() > 0;
        } finally {
            conecta.disconnect();
        }
    }
// ... (Métodos anteriores) ...

    // NUEVO: MOVER UN INSUMO EXISTENTE A OTRO REPORTE (Actualizar FK)
    public boolean moverInsumo(int idBotiquinDetalle, int idNuevoReporte) throws SQLException {
        String sql = "UPDATE botiquindetalle SET IDBORIQUINREGISTRO=? WHERE IDBOTIQUINDETALLE=?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, idNuevoReporte);
            ps.setInt(2, idBotiquinDetalle);
            return ps.executeUpdate() > 0;
        } finally {
            conecta.disconnect();
        }
    }

    // NUEVO: INSERTAR UN INSUMO SUELTO (Para items nuevos creados para OTRO reporte)
    public boolean insertarInsumoIndividual(BotiquinDetalle d) throws SQLException {
        String sql = "INSERT INTO botiquindetalle (IDBOTIQUINITEM, IDBORIQUINREGISTRO, CANTIDADADQUIRIDA, COMUMOREALIZADO, SALDOINVENTARIO, FECHAEXPIRACION) VALUES (?, ?, ?, ?, ?, ?)";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, d.getIdBotiquinItem());
            ps.setInt(2, d.getIdBotiquinRegistro()); // El ID del OTRO reporte
            ps.setInt(3, d.getCantidadAdquirida());
            ps.setInt(4, d.getConsumo());
            ps.setInt(5, d.getSaldo());
            ps.setDate(6, d.getFechaExpiracion());
            return ps.executeUpdate() > 0;
        } finally {
            conecta.disconnect();
        }
    }
}
