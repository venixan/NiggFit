package cl.duoc.niggfit.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    public Connection getCone() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/niggfit";
        String user = "root";
        String pass = "";
        return DriverManager.getConnection(url, user, pass);
    }
}
