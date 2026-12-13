package cl.duoc.niggfit.dao;

import cl.duoc.niggfit.model.Plan;

import java.sql.SQLException;
import java.util.ArrayList;


// DAO (Data Access Object): define las operaciones para acceder a los datos de los planes
// (agregar, listar, buscar, modificar, eliminar). Solo describe QUÉ se puede hacer;
// el CÓMO (conexión y SQL) está en PlanDAOImpl.

public interface PlanDAO {
    boolean agregarPlan(Plan p) throws SQLException;
    ArrayList<Plan> verPlanes() throws SQLException;
    Plan verPlan(String idBuscar) throws  SQLException;
    boolean eliminarPlan(String idEliminar) throws SQLException;
    boolean modificarPlan(Plan p) throws  SQLException;
    int contarPlanesPorCliente(int rut) throws SQLException;

}
