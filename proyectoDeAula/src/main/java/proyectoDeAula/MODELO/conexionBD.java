/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package proyectoDeAula.MODELO;

import java.sql.*;

/**
 *
 * @author mg846
 */
public class conexionBD {
    
    private String jdbcURL;
    private String jdbcUSERName;
    private String jdbcPassword;
    private Connection jdbcConnection ;

    public conexionBD(String jdbcURL, String jdbcUSERName, String jdbcPassword) {
        this.jdbcURL = jdbcURL;
        this.jdbcUSERName = jdbcUSERName;
        this.jdbcPassword = jdbcPassword;
    }
    
    public void connection()throws SQLException{
        if (jdbcConnection == null || jdbcConnection.isClosed()){
            try{
                Class.forName("com.mysql.cj.jdbc.Driver");
                System.out.println("Coneccion exitosa");
            }
            catch(ClassNotFoundException ex){
                System.out.println("Error de Conexion");
                throw new SQLException(ex);
            }
            jdbcConnection = (Connection) DriverManager.getConnection(jdbcURL,jdbcUSERName,jdbcPassword);
        }
    }
    public void disconnect()throws SQLException{
        if (jdbcConnection != null && !jdbcConnection.isClosed()){
            jdbcConnection.close();
        }
    }
    public Connection getjdbcConnection(){
        return jdbcConnection;
    }
}
