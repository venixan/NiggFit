package cl.duoc.niggfit.dao;

import cl.duoc.niggfit.model.Plan;
import cl.duoc.niggfit.utils.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;

public class PlanDAOImpl implements PlanDAO{
    private Connection coneLocal;

    public PlanDAOImpl() {
    }

    @Override
    public boolean agregarPlan(Plan p) throws SQLException {
        boolean inserto = false;
        try {
            coneLocal = new Conexion().getCone();
            guardarCliente(p.getCliente());
            String sql = "INSERT INTO plan (nombre_plan, precio_base, fecha_inicio, estado, tipo, rut_cliente, "
                    + "renovacion_automatica, costo_matricula, porcentaje_descuento, sesiones_evaluacion, "
                    + "cuotas_sin_interes, pases_invitado, dias_congelamiento, id_plan) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            llenarDatos(ps,p);
            int res = ps.executeUpdate();
            if (res == 1 ){
                inserto = true;
            }
        }catch (Exception ex){
            System.err.println(ex.getMessage());
        }finally {
            if (coneLocal != null){
                coneLocal.close();
            }
        }
        return inserto;
    }

    @Override
    public ArrayList<Plan> verPlanes() throws SQLException {

        return null;
    }

    @Override
    public Plan verPlan(String idBuscar) throws SQLException {
        return null;
    }

    @Override
    public boolean eliminarPlan(String idEliminar) throws SQLException {
        return false;
    }

    @Override
    public boolean modificarPlan(Plan p) throws SQLException {
        return false;
    }
}
