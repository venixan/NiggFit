package cl.duoc.niggfit.dao;

import cl.duoc.niggfit.model.*;
import cl.duoc.niggfit.utils.Conexion;

import java.sql.*;
import java.time.LocalDate;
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
        }finally {
            if (coneLocal != null){
                coneLocal.close();
            }
        }
        return inserto;
    }

    @Override
    public ArrayList<Plan> verPlanes() throws SQLException {
        ArrayList<Plan> planes = new ArrayList<>();
        try {
            coneLocal = new  Conexion().getCone();
            String sql = "SELECT * FROM plan p JOIN cliente c ON p.rut_cliente = c.rut ORDER BY p.id_plan";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                planes.add(crearDesdeFila(rs));
            }
        }finally {
            if (coneLocal !=null){
                coneLocal.close();
            }
        }
        return planes;
    }

    @Override
    public Plan verPlan(String idBuscar) throws SQLException {
        Plan p = null;
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM plan p JOIN cliente c ON p.rut_cliente = c.rut WHERE p.id_plan=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, idBuscar);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                p = crearDesdeFila(rs);
            }
        }finally {
            if (coneLocal !=null){
                coneLocal.close();
            }
        }
        return p;
    }

    @Override
    public boolean eliminarPlan(String idEliminar) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            String sql= "DELETE FROM plan Where id_plan=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, idEliminar);
            int res = ps.executeUpdate();
            if (res==1){
                resp = true;
            }
        }finally {
            if (coneLocal !=null){
                coneLocal.close();
            }
        }
        return resp;
    }

    @Override
    public boolean modificarPlan(Plan p) throws SQLException {
        boolean modifico = false;
        try {
            coneLocal = new Conexion().getCone();
            guardarCliente(p.getCliente());
            String sql = "UPDATE plan SET nombre_plan=?, precio_base=?, fecha_inicio=?, estado=?, tipo=?, "
                    + "rut_cliente=?, renovacion_automatica=?, costo_matricula=?, porcentaje_descuento=?, "
                    + "sesiones_evaluacion=?, cuotas_sin_interes=?, pases_invitado=?, dias_congelamiento=? WHERE id_plan=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            llenarDatos(ps,p);
            int res = ps.executeUpdate();
            if (res ==1){
                modifico = true;
            }
        }finally {
            if (coneLocal != null){
                coneLocal.close();
            }
        }
        return modifico;
    }
    // R2: cuenta cuántos planes tiene un cliente (según su RUT) en la base de datos.
    // El Repository usa este número para revisar si el cliente ya llegó al límite de planes :v
    @Override
    public int contarPlanesPorCliente(int rut) throws SQLException {
        int cantidad = 0;
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT COUNT(*) FROM plan WHERE rut_cliente=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setInt(1, rut);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                cantidad = rs.getInt(1);
            }
        } finally {
            if (coneLocal != null) {
                coneLocal.close();
            }
        }
        return cantidad;
    }
    //si el rut no existe lo inserta, pero si ya existe actualiza sus datos rspectivos.
    private void guardarCliente(Cliente c) throws SQLException{
        String sql = "INSERT INTO cliente (rut, dv_rut, nombre_completo, telefono, correo) VALUES (?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE dv_rut=VALUES(dv_rut), nombre_completo=VALUES(nombre_completo), "
                + "telefono=VALUES(telefono), correo=VALUES(correo)";
        PreparedStatement ps = coneLocal.prepareStatement(sql);
        ps.setInt(1,c.getRut());
        ps.setString(2,String.valueOf(c.getDvRut()));
        ps.setString(3,c.getNombreCompleto());
        ps.setInt(4,c.getTelefono());
        ps.setString(5,c.getCorreo());
        ps.executeUpdate();
    }
    //esto es para llenar los datitos de ? (Nos sirve para insert y update porque usan casi el mismo orden)
    private void llenarDatos(PreparedStatement ps, Plan plan) throws SQLException{
        ps.setString(1,plan.getNombrePlan());
        ps.setDouble(2,plan.getPrecioBase());
        ps.setDate(3, Date.valueOf(plan.getFechaInicio()));
        ps.setString(4,plan.getEstado().getDescripcion());
        ps.setInt(6, plan.getCliente().getRut());
        for (int i = 7; i<=12;i++){
            ps.setObject(i,null);
        }
        if (plan instanceof PlanMensual){
            PlanMensual pm = (PlanMensual) plan;
            ps.setString(5,"MENSUAL");
            ps.setString(7, pm.getRenovacionAutomatica());
            ps.setDouble(8,pm.getCostoMatricula());
        }else if (plan instanceof PlanTrimestral){
            PlanTrimestral pt = (PlanTrimestral) plan;
            ps.setString(5,"TRIMESTRAL");
            ps.setDouble(9,pt.getPorcentajeDescuento());
            ps.setInt(10,pt.getSesionesEvaluacion());
        }else {
            PlanAnual pa = (PlanAnual) plan;
            ps.setString(5,"ANUAL");
            ps.setInt(11,pa.getCuotaSinInteres());
            ps.setInt(12,pa.getPasesInvitado());
        }
        ps.setInt(13,plan.getDiasCongelamiento());
        ps.setString(14, plan.getIdPlan());
    }

    private Plan crearDesdeFila(ResultSet rs) throws  SQLException{
        Cliente cliente = new Cliente(rs.getInt("rut"), rs.getString("dv_rut").charAt(0),
                rs.getString("nombre_completo"), rs.getInt("telefono"), rs.getString("correo"));

        String id = rs.getString("id_plan");
        String nombre = rs.getString("nombre_plan");
        double precio = rs.getDouble("precio_base");
        LocalDate inicio = rs.getDate("fecha_inicio").toLocalDate();
        Estado estado = buscarEstado(rs.getString("estado"));
        String tipo = rs.getString("tipo");

        Plan plan;
        if (tipo.equalsIgnoreCase("MENSUAL")) {
            plan = new PlanMensual(id, nombre, precio, inicio, cliente, estado,
                    rs.getString("renovacion_automatica"), rs.getDouble("costo_matricula"));
        } else if (tipo.equalsIgnoreCase("TRIMESTRAL")) {
            plan = new PlanTrimestral(id, nombre, precio, inicio, cliente, estado,
                    rs.getDouble("porcentaje_descuento"), rs.getInt("sesiones_evaluacion"));
        } else {
            plan = new PlanAnual(id, nombre, precio, inicio, cliente, estado,
                    rs.getInt("cuotas_sin_interes"), rs.getInt("pases_invitado"));
        }
        plan.setDiasCongelamiento(rs.getInt("dias_congelamiento"));
        return plan;
    }
    private Estado buscarEstado(String texto) {
        for (Estado e : Estado.values()) {
            if (e.getDescripcion().equalsIgnoreCase(texto)) {
                return e;
            }
        }
        return Estado.PENDIENTE_DE_PAGO;
    }

}
