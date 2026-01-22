package proyectoDeAula.MODELO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DAOusuario {

    private conexionBD conecta;

    public DAOusuario(String jdbcURL, String jdbcUSERName, String jdbcPassword) throws SQLException {
        conecta = new conexionBD(jdbcURL, jdbcUSERName, jdbcPassword);
    }

// ==========================================
    // 1. REGISTRAR USUARIO (INSERT INTO)
    // ==========================================
    public String registrarUsuarioSeguro(users u) {
        // 1. Validaciones de Campos Vacíos
        if (esVacio(u.getNombreApellido()) || esVacio(u.getCorreoInstituto())
                || esVacio(u.getCarrera()) || esVacio(u.getPassword())
                || esVacio(u.getRolUsuario())) {
            return "ERROR_CAMPOS_VACIOS";
        }

        // 2. Validar Cédula Positiva
        if (u.getCedula() <= 0) {
            return "ERROR_CEDULA_INVALIDA";
        }

        // 3. Validar que el Rol sea uno de los 3 permitidos (Seguridad extra)
        String rol = u.getRolUsuario();
        if (!rol.equals("ADMIN") && !rol.equals("DOCENTE") && !rol.equals("ESTUDIANTE")) {
            return "ERROR_ROL_NO_VALIDO";
        }

        // 4. Validar Duplicados (Correo o Cédula ya existen)
        if (existeUsuario(u.getCorreoInstituto(), u.getCedula(), 0)) {
            return "ERROR_DUPLICADO";
        }

        // 5. EJECUTAR EL INSERT
        String sql = "INSERT INTO usuarios (NOMBREAPELLIDO, CEDULA, CORREOINSTITUTO, CARRERA, PASSWORD, ROLUSUARIO, ESTADOUSUARIO) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            conecta.connection();
            try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
                ps.setString(1, u.getNombreApellido());
                ps.setInt(2, u.getCedula());
                ps.setString(3, u.getCorreoInstituto());
                ps.setString(4, u.getCarrera());
                ps.setString(5, u.getPassword());
                ps.setString(6, u.getRolUsuario()); // Inserta: ADMIN, ESTUDIANTE o DOCENTE
                ps.setString(7, "ACTIVO"); // Siempre activo al crearse

                if (ps.executeUpdate() > 0) {
                    return "EXITO";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR_SQL: " + e.getMessage();
        } finally {
            try {
                conecta.disconnect();
            } catch (SQLException e) {
            }
        }

        return "ERROR_DESCONOCIDO";
    }

    // ==========================================
    // MÉTODOS DE SOPORTE (Lectura y Validación)
    // ==========================================
    private boolean esVacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    private boolean existeUsuario(String correo, int cedula, int idExcluir) {
        // Verifica si el correo o cédula ya están en uso por otro usuario
        String sql = "SELECT IDUSUARIO FROM usuarios WHERE (CORREOINSTITUTO = ? OR CEDULA = ?) AND IDUSUARIO != ?";
        try {
            conecta.connection();
            try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
                ps.setString(1, correo);
                ps.setInt(2, cedula);
                ps.setInt(3, idExcluir);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next(); // Retorna true si encontró coincidencia
                }
            }
        } catch (SQLException e) {
            return true;
        } // Ante error, bloqueamos por seguridad
        finally {
            try {
                conecta.disconnect();
            } catch (SQLException e) {
            }
        }
    }

    // ==========================================
    // 2. ACTUALIZAR USUARIO (CON VALIDACIONES)
    // ==========================================
    public String actualizarUsuarioSeguro(users u) {
        System.out.println(">>>>> [DAO] Entrando a actualizarUsuarioSeguro");

        // 1. Validar ID antes de nada
        if (u.getIdUsuario() <= 0) {
            System.out.println(">>>>> [DAO] ERROR CRÍTICO: El ID del usuario es 0 o negativo. Imposible actualizar.");
            return "ERROR_ID_INVALIDO";
        }

        // 2. Validar vacíos
        if (esVacio(u.getNombreApellido()) || esVacio(u.getCorreoInstituto())
                || esVacio(u.getCarrera()) || esVacio(u.getRolUsuario())
                || esVacio(u.getEstadoUsuario()) || u.getCedula() <= 0) {
            System.out.println(">>>>> [DAO] ERROR: Se detectaron campos vacíos obligatorios.");
            // Imprimir cuál está vacío para depurar
            if (esVacio(u.getCarrera())) {
                System.out.println(">>>>> [DAO] OJO: La carrera llegó vacía o nula.");
            }
            return "ERROR_CAMPOS_VACIOS";
        }

        // 3. Validar duplicados
        if (existeUsuario(u.getCorreoInstituto(), u.getCedula(), u.getIdUsuario())) {
            System.out.println(">>>>> [DAO] ERROR: Duplicado encontrado (correo o cédula repetida).");
            return "ERROR_DUPLICADO";
        }

        boolean cambiarPass = !esVacio(u.getPassword());
        String sql = cambiarPass
                ? "UPDATE usuarios SET NOMBREAPELLIDO=?, CEDULA=?, CORREOINSTITUTO=?, CARRERA=?, PASSWORD=?, ROLUSUARIO=?, ESTADOUSUARIO=? WHERE IDUSUARIO=?"
                : "UPDATE usuarios SET NOMBREAPELLIDO=?, CEDULA=?, CORREOINSTITUTO=?, CARRERA=?, ROLUSUARIO=?, ESTADOUSUARIO=? WHERE IDUSUARIO=?";

        System.out.println(">>>>> [DAO] Ejecutando SQL: " + sql);

        try {
            conecta.connection();
            try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
                ps.setString(1, u.getNombreApellido());
                ps.setInt(2, u.getCedula());
                ps.setString(3, u.getCorreoInstituto());
                ps.setString(4, u.getCarrera());

                int indexWhere = 0;

                if (cambiarPass) {
                    ps.setString(5, u.getPassword());
                    ps.setString(6, u.getRolUsuario());
                    ps.setString(7, u.getEstadoUsuario());
                    ps.setInt(8, u.getIdUsuario()); // El ID va al final
                    indexWhere = 8;
                } else {
                    ps.setString(5, u.getRolUsuario());
                    ps.setString(6, u.getEstadoUsuario());
                    ps.setInt(7, u.getIdUsuario()); // El ID va al final
                    indexWhere = 7;
                }

                System.out.println(">>>>> [DAO] Parámetro WHERE IDUSUARIO puesto en índice: " + indexWhere + " con valor: " + u.getIdUsuario());

                int filas = ps.executeUpdate();
                System.out.println(">>>>> [DAO] Filas afectadas en BD: " + filas);

                if (filas > 0) {
                    return "EXITO";
                } else {
                    System.out.println(">>>>> [DAO] ALERTA: La sentencia corrió pero no encontró el ID " + u.getIdUsuario() + " en la tabla.");
                    return "ERROR_NO_ENCONTRADO";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println(">>>>> [DAO] EXCEPCIÓN SQL: " + e.getMessage());
            return "ERROR_SQL: " + e.getMessage();
        } finally {
            try {
                conecta.disconnect();
            } catch (SQLException e) {
            }
        }
    }// ==========================================
    // 3. ELIMINAR USUARIO (BORRADO EN CASCADA TOTAL)
    // ==========================================

    public String eliminarUsuarioSeguro(int idUsuario) {
        // --- 1. RAMA INCIDENTES ---
        String sqlEvidencia = "DELETE FROM evidencia WHERE IDINCIDENTE IN (SELECT IDINCIDENTE FROM incidente WHERE IDUSUARIO = ?)";
        String sqlIncidente = "DELETE FROM incidente WHERE IDUSUARIO = ?";

        // --- 2. RAMA BOTIQUINES (NIETOS Y LUEGO HIJO) ---
        // Borrar detalles del botiquín (Nietos)
        String sqlBotDetalle = "DELETE FROM botiquindetalle WHERE IDBORIQUINREGISTRO IN (SELECT IDBORIQUINREGISTRO FROM botiquinregsitro WHERE IDUSUARIO = ?)";
        // Borrar archivos del botiquín (Nietos)
        String sqlBotArchivo = "DELETE FROM botiquinarchivo WHERE IDBORIQUINREGISTRO IN (SELECT IDBORIQUINREGISTRO FROM botiquinregsitro WHERE IDUSUARIO = ?)";
        // Borrar el registro del botiquín (Hijo)
        String sqlBotiquin = "DELETE FROM botiquinregsitro WHERE IDUSUARIO = ?";

        String sqlExtintor = "DELETE FROM extintor WHERE IDUSUARIO = ?";

        String sqlUsuario = "DELETE FROM usuarios WHERE IDUSUARIO = ?";

        // Corrección: try-catch para la conexión
        try {
            conecta.connection();
        } catch (SQLException e) {
            return "ERROR_CONEXION: " + e.getMessage();
        }

        Connection conn = conecta.getjdbcConnection();

        try {
            conn.setAutoCommit(false); // Iniciar Transacción

            // A. LIMPIEZA DE INCIDENTES
            try (PreparedStatement ps = conn.prepareStatement(sqlEvidencia)) {
                ps.setInt(1, idUsuario);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlIncidente)) {
                ps.setInt(1, idUsuario);
                ps.executeUpdate();
            }

            // B. LIMPIEZA DE BOTIQUINES (Aquí estaba el error antes)
            try (PreparedStatement ps = conn.prepareStatement(sqlBotDetalle)) {
                ps.setInt(1, idUsuario);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlBotArchivo)) {
                ps.setInt(1, idUsuario);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlBotiquin)) {
                ps.setInt(1, idUsuario);
                ps.executeUpdate();
            }

            // C. LIMPIEZA DE EXTINTORES (Prevenir futuro error)
            try (PreparedStatement ps = conn.prepareStatement(sqlExtintor)) {
                ps.setInt(1, idUsuario);
                ps.executeUpdate();
            }

            // D. FINALMENTE BORRAR AL USUARIO
            try (PreparedStatement ps = conn.prepareStatement(sqlUsuario)) {
                ps.setInt(1, idUsuario);
                int filas = ps.executeUpdate();

                if (filas > 0) {
                    conn.commit();
                    return "EXITO";
                } else {
                    conn.rollback();
                    return "ERROR_NO_ENCONTRADO";
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                conn.rollback();
            } catch (SQLException ex) {
            }

            // Si salta otro error de llave foránea, te dirá cual es
            if (e.getErrorCode() == 1451) {
                return "ERROR_TIENE_MAS_REGISTROS_ASOCIADOS: " + e.getMessage();
            }
            return "ERROR_SQL: " + e.getMessage();
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                conecta.disconnect();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ==========================================
    public users obtenerPorId(int id) throws SQLException {
        users u = null;
        String sql = "SELECT * FROM usuarios WHERE IDUSUARIO = ?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    u = mapResultSetToUser(rs);
                }
            }
        } finally {
            conecta.disconnect();
        }
        return u;
    }

    public List<users> buscarUsuarios(String criterio) throws SQLException {
        List<users> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE NOMBREAPELLIDO LIKE ? OR CORREOINSTITUTO LIKE ?";
        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
            String busqueda = "%" + criterio + "%";
            ps.setString(1, busqueda);
            ps.setString(2, busqueda);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapResultSetToUser(rs));
                }
            }
        } finally {
            conecta.disconnect();
        }
        return lista;
    }

    public users seleccionarPorCorreo(String correo) {
        users u = null;
        String sql = "SELECT * FROM usuarios WHERE CORREOINSTITUTO = ? LIMIT 1";
        try {
            conecta.connection();
            try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql)) {
                ps.setString(1, correo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        u = mapResultSetToUser(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                conecta.disconnect();
            } catch (SQLException ex) {
            }
        }
        return u;
    }

    private users mapResultSetToUser(ResultSet rs) throws SQLException {
        users u = new users();
        u.setIdUsuario(rs.getInt("IDUSUARIO"));
        u.setNombreApellido(rs.getString("NOMBREAPELLIDO"));
        u.setCedula(rs.getInt("CEDULA"));
        u.setCorreoInstituto(rs.getString("CORREOINSTITUTO"));
        u.setCarrera(rs.getString("CARRERA"));
        u.setPassword(rs.getString("PASSWORD"));
        u.setRolUsuario(rs.getString("ROLUSUARIO"));
        u.setEstadoUsuario(rs.getString("ESTADOUSUARIO"));
        return u;
    }

// ==========================================
// LISTAR TODOS LOS USUARIOS (Para llenar el Select) 
// ==========================================
    public List<users> listarUsuarios() throws SQLException {
        List<users> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE ESTADOUSUARIO = 'ACTIVO' ORDER BY NOMBREAPELLIDO ASC";

        conecta.connection();
        try (PreparedStatement ps = conecta.getjdbcConnection().prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapResultSetToUser(rs));
            }
        } finally {
            conecta.disconnect();
        }
        return lista;
    }
}
