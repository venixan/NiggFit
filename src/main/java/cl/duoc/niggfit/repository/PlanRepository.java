package cl.duoc.niggfit.repository;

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
    private Connection coneLocal;

    public PlanRepository() {
    }

    //Los 5 métodos: agregar, ver todos, ver uno, eliminar y modificar
    public boolean agregarPlan(Plan p) throws SQLException {
        boolean inserto = false;
        try {
            coneLocal = new Conexion().getCone();
            guardarCliente(p.getCliente()); //primero el cliente, por la clave foránea
            String sql = "INSERT INTO plan (nombre_plan, precio_base, fecha_inicio, estado, tipo, rut_cliente, "
                    + "renovacion_automatica, costo_matricula, porcentaje_descuento, sesiones_evaluacion, "
                    + "cuotas_sin_interes, pases_invitado, id_plan) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            llenarDatos(ps, p);
            int res = ps.executeUpdate();
            if (res == 1) {
                inserto = true;
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            if (coneLocal != null) {
                coneLocal.close();
            }
        }
        return inserto;
    }

    public ArrayList<Plan> verPlanes() throws SQLException {
        ArrayList<Plan> planes = new ArrayList<>();
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM plan p JOIN cliente c ON p.rut_cliente = c.rut ORDER BY p.id_plan";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                planes.add(crearDesdeFila(rs));
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            if (coneLocal != null) {
                coneLocal.close();
            }
        }
        return planes;
    }

    public Plan verPlan(String idBuscar) throws SQLException {
        Plan p = null;
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM plan p JOIN cliente c ON p.rut_cliente = c.rut WHERE p.id_plan=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, idBuscar);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                p = crearDesdeFila(rs);
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            if (coneLocal != null) {
                coneLocal.close();
            }
        }
        return p;
    }

    public boolean eliminarPlan(String idEliminar) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            String sql = "DELETE FROM plan WHERE id_plan=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, idEliminar);
            int res = ps.executeUpdate();
            if (res == 1) {
                resp = true;
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            if (coneLocal != null) {
                coneLocal.close();
            }
        }
        return resp;
    }

    public boolean modificarPlan(Plan p) throws SQLException {
        boolean modifico = false;
        try {
            coneLocal = new Conexion().getCone();
            guardarCliente(p.getCliente());
            String sql = "UPDATE plan SET nombre_plan=?, precio_base=?, fecha_inicio=?, estado=?, tipo=?, "
                    + "rut_cliente=?, renovacion_automatica=?, costo_matricula=?, porcentaje_descuento=?, "
                    + "sesiones_evaluacion=?, cuotas_sin_interes=?, pases_invitado=? WHERE id_plan=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            llenarDatos(ps, p);
            int res = ps.executeUpdate();
            if (res == 1) {
                modifico = true;
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            if (coneLocal != null) {
                coneLocal.close();
            }
        }
        return modifico;
    }

    //----- Métodos de apoyo (private: solo se usan dentro de esta clase) -----

    //Si el RUT no existe lo inserta; si ya existe, actualiza sus datos
    private void guardarCliente(Cliente c) throws SQLException {
        String sql = "INSERT INTO cliente (rut, dv_rut, nombre_completo, telefono, correoElectronico) VALUES (?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE dv_rut=VALUES(dv_rut), nombre_completo=VALUES(nombre_completo), "
                + "telefono=VALUES(telefono), correoElectronico=VALUES(correo)";
        PreparedStatement ps = coneLocal.prepareStatement(sql);
        ps.setInt(1, c.getRut());
        ps.setString(2, String.valueOf(c.getDvRut()));
        ps.setString(3, c.getNombreCompleto());
        ps.setInt(4, c.getTelefono());
        ps.setString(5, c.getCorreoElectronico());
        ps.executeUpdate();
    }

    //Rellena los 13 signos ? (sirve para INSERT y UPDATE porque usan el mismo orden)
    private void llenarDatos(PreparedStatement ps, Plan plan) throws SQLException {
        ps.setString(1, plan.getNombrePlan());
        ps.setDouble(2, plan.getPrecioBase());
        ps.setDate(3, Date.valueOf(plan.getFechaInicio()));
        ps.setString(4, plan.getEstado().getDescripcion());
        ps.setInt(6, plan.getCliente().getRut());

        // Del 7 al 12 parten vacíos (NULL); cada tipo llena solo los suyos
        for (int i = 7; i <= 12; i++) {
            ps.setObject(i, null);
        }

        if (plan instanceof PlanMensual) {
            PlanMensual pm = (PlanMensual) plan;
            ps.setString(5, "MENSUAL");
            ps.setString(7, pm.getRenovacionAutomatica());
            ps.setDouble(8, pm.getCostoMatricula());
        } else if (plan instanceof PlanTrimestral) {
            PlanTrimestral pt = (PlanTrimestral) plan;
            ps.setString(5, "TRIMESTRAL");
            ps.setDouble(9, pt.getPorcentajeDescuento());
            ps.setInt(10, pt.getSesionesEvaluacion());
        } else {
            PlanAnual pa = (PlanAnual) plan;
            ps.setString(5, "ANUAL");
            ps.setInt(11, pa.getCuotaSinInteres());
            ps.setInt(12, pa.getPasesInvitado());
        }

        ps.setString(13, plan.getIdPlan());
    }

    // Convierte una fila de la base de datos en un objeto Java
    private Plan crearDesdeFila(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getInt("rut"), rs.getString("dv_rut").charAt(0),
                rs.getString("nombre_completo"), rs.getInt("telefono"), rs.getString("correoElectronico"));

        String id = rs.getString("id_plan");
        String nombre = rs.getString("nombre_plan");
        double precio = rs.getDouble("precio_base");
        LocalDate inicio = rs.getDate("fecha_inicio").toLocalDate();
        Estado estado = buscarEstado(rs.getString("estado"));
        String tipo = rs.getString("tipo");

        if (tipo.equals("MENSUAL")) {
            return new PlanMensual(id, nombre, precio, inicio, cliente, estado,
                    rs.getString("renovacion_automatica"), rs.getDouble("costo_matricula"));
        } else if (tipo.equals("TRIMESTRAL")) {
            return new PlanTrimestral(id, nombre, precio, inicio, cliente, estado,
                    rs.getDouble("porcentaje_descuento"), rs.getInt("sesiones_evaluacion"));
        } else {
            return new PlanAnual(id, nombre, precio, inicio, cliente, estado,
                    rs.getInt("cuotas_sin_interes"), rs.getInt("pases_invitado"));
        }
    }

    // La base guarda "Pendiente de Pago"; aquí encontramos el Estado que tiene ese texto
    private Estado buscarEstado(String texto) {
        for (Estado e : Estado.values()) {
            if (e.getDescripcion().equalsIgnoreCase(texto)) {
                return e;
            }
        }
        return Estado.ACTIVO;
    }
}
