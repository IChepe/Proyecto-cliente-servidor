/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *la conexion con la base de datos lo mismo con  el profe solo cambia el nomnre 
 * @author gabri
 */
public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/kahoot_db?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String CLAVE = "1921681204120411";//esto se cambia dependiendo la pc 
    
    static{
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch(ClassNotFoundException ex){
            System.out.println("No se pudo cargar el controlador de MySQL: " + ex.getLocalizedMessage());
        }
    }
    
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, CLAVE);
    }
    
    
}
