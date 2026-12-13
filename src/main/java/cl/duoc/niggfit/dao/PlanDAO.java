package cl.duoc.niggfit.dao;

import cl.duoc.niggfit.model.Plan;

import java.sql.SQLException;
import java.util.ArrayList;

public interface PlanDAO {
    boolean agregarPlan(Plan p) throws SQLException;
    ArrayList<Plan> verPlanes() throws SQLException;
    Plan verPlan(String idBuscar) throws  SQLException;
    boolean eliminarPlan(String idEliminar) throws SQLException;
    boolean modificarPlan(Plan p) throws  SQLException;

}
