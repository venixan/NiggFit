package cl.duoc.niggfit.repository;

import cl.duoc.niggfit.dao.PlanDAO;
import cl.duoc.niggfit.dao.PlanDAOImpl;
import cl.duoc.niggfit.exception.ReglaNegocioException;
import cl.duoc.niggfit.model.Plan;

import java.sql.SQLException;
import java.util.ArrayList;

// Se usa JOIN porque el plan solo guarda el RUT del cliente (clave foránea).
// El JOIN une las tablas plan y cliente por ese RUT (p.rut_cliente = c.rut) :3
// y trae los datos de ambos en una sola fila, para armar el Plan con su Cliente.



public class PlanRepository {
    // máximo de planes por cliente
    public static final int LIMITE_PLANES_POR_CLIENTE = 3;

    private PlanDAO dao = new PlanDAOImpl();

    public PlanRepository() {
    }

    // antes de guardar, revisa que el cliente no haya llegado al límite de planes
    public boolean agregarPlan(Plan p) throws SQLException, ReglaNegocioException {
        int cantidad = dao.contarPlanesPorCliente(p.getCliente().getRut());
        if (cantidad >= LIMITE_PLANES_POR_CLIENTE) {
            throw new ReglaNegocioException("El cliente ya tiene " + cantidad
                    + " planes y el máximo permitido es " + LIMITE_PLANES_POR_CLIENTE);
        }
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

    //
    // solo se revisa el límite si el plan se pasa a OTRO cliente.
    // Si sigue siendo del mismo cliente, no cambia cuántos planes tiene.
    public boolean modificarPlan(Plan p) throws SQLException, ReglaNegocioException {
        Plan planGuardado = dao.verPlan(p.getIdPlan());
        int rutNuevo = p.getCliente().getRut();
        if (planGuardado == null || planGuardado.getCliente().getRut() != rutNuevo) {
            int cantidad = dao.contarPlanesPorCliente(rutNuevo);
            if (cantidad >= LIMITE_PLANES_POR_CLIENTE) {
                throw new ReglaNegocioException("El cliente ya tiene " + cantidad
                        + " planes y el máximo permitido es " + LIMITE_PLANES_POR_CLIENTE);
            }
        }
        return dao.modificarPlan(p);
    }
}