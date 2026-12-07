package cl.duoc.niggfit.utils;

import java.sql.Connection;

public class Conexion {
    private Connection cone;

    public Conexion(){
        try {


        }catch (Exception ex){
            System.err.println(ex.getMessage());
        }
    }
    public Connection getCone(){
        return cone;
    }
}
