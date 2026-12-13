package cl.duoc.niggfit.repository;

import cl.duoc.niggfit.dao.PlanDAO;
import cl.duoc.niggfit.dao.PlanDAOImpl;
import cl.duoc.niggfit.model.Cliente;
import cl.duoc.niggfit.model.Estado;
import cl.duoc.niggfit.model.Plan;
import cl.duoc.niggfit.model.PlanAnual;
import cl.duoc.niggfit.model.PlanMensual;
import cl.duoc.niggfit.model.PlanTrimestral;
import cl.duoc.niggfit.utils.Conexion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class PlanRepository {
    private PlanDAO dao = new PlanDAOImpl();

    public PlanRepository() {
    }

    public boolean agregarPlan(Plan p) throws SQLException {
        return dao.agregarPlan(p);
    }

    public ArrayList<Plan> verPlanes() throws SQLException {
        return dao.verPlanes();
    }

    public Plan verPlan(String idBuscar) throws SQLException {
        return dao.verPlan(idBuscar);
    }

    public boolean eliminarPlan(String idEliminar) throws SQLException {
        return dao.eliminarPlan(idEliminar);
    }

    public boolean modificarPlan(Plan p) throws SQLException {
        return dao.modificarPlan(p);
    }
}
