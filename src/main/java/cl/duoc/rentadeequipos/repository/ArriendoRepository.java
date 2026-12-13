package cl.duoc.rentadeequipos.repository;

import cl.duoc.rentadeequipos.model.*;
import cl.duoc.rentadeequipos.utils.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

public class ArriendoRepository {

    private Connection coneLocal;

    //si no agregan constructor vacio, nada funcionarÃ¡.
    public ArriendoRepository() {
    }


    //CRUD:
    public boolean registrarArriendo(Arriendo a) throws SQLException {
        boolean resp = false;
        try{
            coneLocal = new Conexion().getCone();
            if (coneLocal == null) return false;
            String sql = "INSERT INTO arriendo VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = coneLocal.prepareStatement(sql);

            ps.setString(1, a.getCodigoArriendo());
            ps.setInt(2, a.getClienteAsociado().getCodigoCliente());

            ps.setString(4, a.getFechaInicio());
            ps.setString(5, a.getFechaTermino());
            ps.setString(6, a.getEstado());
            ps.setString(7, a.getMarca());
            ps.setString(8, a.getModelo());

            if(a instanceof ArriendoBicicleta b){
                ps.setString(3, "Bicicleta");
                ps.setString(9, b.getTallaMarco());
                ps.setString(10, b.getTipoBicicleta());
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.VARCHAR);
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.INTEGER);
                ps.setNull(15, Types.VARCHAR);
            }else if(a instanceof ArriendoKayak k){
                ps.setString(3, "Kayak");
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
                ps.setInt(11, k.getCapacidad());
                ps.setString(12, k.getTipoKayak());
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.INTEGER);
                ps.setNull(15, Types.VARCHAR);
            }else if(a instanceof ArriendoCamping c){
                ps.setString(3, "Camping");
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.VARCHAR);
                ps.setInt(13, c.getCapacidadCarpas());
                ps.setInt(14, c.getCantidadSacos());
                ps.setString(15, c.getClasificacion());
            }

            int i = ps.executeUpdate();
            if(i==1){
                Calculable calculable = (Calculable) a;
                a.setValor(String.valueOf(calculable.calcularValor()));
                resp = true;
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            if (coneLocal != null) coneLocal.close();
        }
        return resp;
    }

    public boolean modificarArriendo(Arriendo a) throws SQLException {
        boolean resp = false;
        try{
            coneLocal = new Conexion().getCone();
            if (coneLocal == null) return false;
            String sql = "UPDATE arriendo SET codigo_cliente=?, tipo_arriendo=?, fecha_inicio=?, fecha_termino=?, estado=?, marca=?, modelo=?, talla_marco=?, tipo_bicicleta=?, capacidad=?, tipo_kayak=?, capacidad_carpa=?, cantidad_sacos=?, clasificacion=? WHERE codigo_arriendo=? AND estado=? AND estado<>?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);

            ps.setInt(1, a.getClienteAsociado().getCodigoCliente());
            ps.setString(3, a.getFechaInicio());
            ps.setString(4, a.getFechaTermino());
            ps.setString(5, a.getEstado());
            ps.setString(6, a.getMarca());
            ps.setString(7, a.getModelo());
            ps.setString(15, a.getCodigoArriendo());
            ps.setString(16, a.getEstado());
            ps.setString(17, Arriendo.ESTADOS.get(Arriendo.ESTADOS.size()-1));

            if(a instanceof ArriendoBicicleta b){
                ps.setString(2, "Bicicleta");
                ps.setString(8, b.getTallaMarco());
                ps.setString(9, b.getTipoBicicleta());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.VARCHAR);
            }else if(a instanceof ArriendoKayak k){
                ps.setString(2, "Kayak");
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, k.getCapacidad());
                ps.setString(11, k.getTipoKayak());
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.VARCHAR);
            }else if(a instanceof ArriendoCamping c){
                ps.setString(2, "Camping");
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
                ps.setInt(12, c.getCapacidadCarpas());
                ps.setInt(13, c.getCantidadSacos());
                ps.setString(14, c.getClasificacion());
            }

            int i = ps.executeUpdate();
            if(i==1){
                Calculable calculable = (Calculable) a;
                a.setValor(String.valueOf(calculable.calcularValor()));
                resp = true;
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            if (coneLocal != null) coneLocal.close();
        }
        return resp;
    }

    public boolean eliminarArriendo(String codigoArriendo) throws SQLException {
        boolean resp = false;
        try{
            coneLocal = new Conexion().getCone();
            if (coneLocal == null) return false;
            String sql = "DELETE FROM arriendo WHERE codigo_arriendo=? AND estado<>?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, codigoArriendo );
            ps.setString(2, Arriendo.ESTADOS.get(Arriendo.ESTADOS.size()-1));

            int i = ps.executeUpdate();
            if(i==1){
                resp = true;
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            if (coneLocal != null) coneLocal.close();
        }
        return resp;
    }

    public ArrayList<Arriendo> obtenerArriendos() throws SQLException {
        ArrayList<Arriendo> arriendos = new ArrayList<>();
        try{
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM arriendo INNER JOIN cliente ON arriendo.codigo_cliente = cliente.codigo_cliente";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while( rs.next() ){
                String codigoArriendo = rs.getString("codigo_arriendo");
                int codigoCliente = rs.getInt("codigo_cliente");
                String fechaInicio = rs.getString("fecha_inicio");
                String fechaTermino = rs.getString("fecha_termino");
                String estado = rs.getString("estado");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");

                Cliente cliente = new Cliente();
                cliente.setCodigoCliente(codigoCliente);
                cliente.setNombreCliente(rs.getString("nombre_completo"));
                cliente.setTelefono(rs.getString("telefono"));
                cliente.setCorreo(rs.getString("correo"));

                String tipo = rs.getString("tipo_arriendo");
                Arriendo a;

                if ("Bicicleta".equals(tipo)) {
                    a = new ArriendoBicicleta(
                            codigoArriendo, cliente, fechaInicio, fechaTermino, estado, marca, modelo,
                            null, rs.getString("talla_marco"), rs.getString("tipo_bicicleta"));
                } else if ("Kayak".equals(tipo)) {
                    a = new ArriendoKayak(
                            codigoArriendo, cliente, fechaInicio, fechaTermino, estado, marca, modelo,
                            null, rs.getInt("capacidad"), rs.getString("tipo_kayak"));
                } else {
                    a = new ArriendoCamping(
                            codigoArriendo, cliente, fechaInicio, fechaTermino, estado, marca, modelo,
                            null, rs.getInt("capacidad_carpa"), rs.getInt("cantidad_sacos"),
                            rs.getString("clasificacion"));
                }

                Calculable calculable = (Calculable) a;
                a.setValor(String.valueOf(calculable.calcularValor()));

                arriendos.add(a);
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            if (coneLocal != null) coneLocal.close();
        }
        return arriendos;
    }

    public Arriendo obtenerArriendo(String codigoArriendo) throws SQLException {
        Arriendo a = null;
        try{
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM arriendo INNER JOIN cliente ON arriendo.codigo_cliente = cliente.codigo_cliente WHERE arriendo.codigo_arriendo=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, codigoArriendo);

            ResultSet rs = ps.executeQuery();
            while( rs.next() ){
                Cliente cliente = new Cliente();
                cliente.setCodigoCliente(rs.getInt("codigo_cliente"));
                cliente.setNombreCliente(rs.getString("nombre_completo"));
                cliente.setTelefono(rs.getString("telefono"));
                cliente.setCorreo(rs.getString("correo"));

                String tipo = rs.getString("tipo_arriendo");

                String fechaInicio = rs.getString("fecha_inicio");
                String fechaTermino = rs.getString("fecha_termino");
                String estado = rs.getString("estado");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");

                if ("Bicicleta".equals(tipo)) {
                    a = new ArriendoBicicleta(
                            codigoArriendo, cliente, fechaInicio, fechaTermino, estado, marca, modelo,
                            null, rs.getString("talla_marco"), rs.getString("tipo_bicicleta"));
                } else if ("Kayak".equals(tipo)) {
                    a = new ArriendoKayak(
                            codigoArriendo, cliente, fechaInicio, fechaTermino, estado, marca, modelo,
                            null, rs.getInt("capacidad"), rs.getString("tipo_kayak"));
                } else {
                    a = new ArriendoCamping(
                            codigoArriendo, cliente, fechaInicio, fechaTermino, estado, marca, modelo,
                            null, rs.getInt("capacidad_carpa"), rs.getInt("cantidad_sacos"),
                            rs.getString("clasificacion"));
                }

                Calculable calculable = (Calculable) a;
                a.setValor(String.valueOf(calculable.calcularValor()));
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            if (coneLocal != null) coneLocal.close();
        }
        return a;
    }


    // Avanza exactamente un estado y verifica el estado previo en el UPDATE (operación atómica).
    public boolean avanzarEstado(String codigoArriendo, String estadoActual, String estadoSiguiente) throws SQLException {
        if (!java.util.Objects.equals(Arriendo.siguienteEstado(estadoActual), estadoSiguiente)) {
            return false;
        }
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            if (coneLocal == null) return false;
            String sql = "UPDATE arriendo SET estado=? WHERE codigo_arriendo=? AND estado=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, estadoSiguiente);
            ps.setString(2, codigoArriendo);
            ps.setString(3, estadoActual);
            resp = ps.executeUpdate() == 1;
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            if (coneLocal != null) coneLocal.close();
        }
        return resp;
    }

}
