package cl.duoc.rentadeequipos.repository;

import cl.duoc.rentadeequipos.model.Cliente;
import cl.duoc.rentadeequipos.utils.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ClienteRepository {
    private Connection coneLocal;

    public ClienteRepository() {
    }
    public Boolean registrarCliente(Cliente c) throws SQLException{

        boolean resp = false;

        try {
            coneLocal = new Conexion().getCone();

            String sql = " INSERT INTO cliente VALUES (?, ?, ?, ?)";

            PreparedStatement ps = coneLocal.prepareStatement(sql);

            ps.setInt(1, c.getCodigoCliente());
            ps.setString(2, c.getNombreCliente());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());

            int i =ps.executeUpdate();

            if (i==1){
                resp = true;
            }

        }catch (Exception ex){
            System.err.println(ex.getMessage());
        }finally {
            if (coneLocal != null) coneLocal.close();
        }
        return resp;
    }



    public boolean modificarCliente(Cliente c) throws SQLException {
        boolean resp = false;

        try {
            coneLocal = new Conexion().getCone();

            String sql = "UPDATE cliente SET nombre_completo = ?, telefono = ?, correo = ? WHERE codigo_cliente = ?";

            PreparedStatement ps = coneLocal.prepareStatement(sql);

            ps.setString(1, c.getNombreCliente());
            ps.setString(2, c.getTelefono());
            ps.setString(3, c.getCorreo());
            ps.setInt(4, c.getCodigoCliente());

            int i = ps.executeUpdate();

            if (i==1) {
                resp = true;
            }

        }catch (Exception ex) {
            System.err.println(ex.getMessage());
        }finally {
            if (coneLocal != null) coneLocal.close();
        }
        return resp;
    }



    public boolean eliminarCliente(int codigoCliente) throws SQLException {
        boolean resp = false;

        try {
            coneLocal = new Conexion().getCone();

            String sql = "DELETE FROM cliente WHERE codigo_cliente = ?";

            PreparedStatement ps = coneLocal.prepareStatement(sql);

            ps.setInt(1, codigoCliente);

            int i = ps.executeUpdate();

            if (i==1) {
                resp = true;
            }

        }catch (Exception ex) {
            System.err.println(ex.getMessage());
        }finally {
            if (coneLocal != null) coneLocal.close();
        }
        return resp;
    }



    public ArrayList<Cliente> obtenerClientes() throws SQLException{
        ArrayList<Cliente> clientes = new ArrayList<>();

        try {
            coneLocal = new Conexion().getCone();

            String sql = "SELECT * FROM cliente";
            PreparedStatement ps = coneLocal.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cliente c;
                int codigiCliente = rs.getInt(1);
                String nombreCliente = rs.getString(2);
                String telefono = rs.getString(3);
                String correo = rs.getString(4);

                c = new Cliente(codigiCliente, nombreCliente, telefono, correo);

                clientes.add(c);
            }

        }catch (Exception ex){
            System.err.println(ex.getMessage());

        }finally {
            if (coneLocal != null) coneLocal.close();
        }
        return clientes;

    }



    public Cliente obtenerCliente(int codogoCliente) throws  SQLException {

        Cliente c = null;

        try {
            coneLocal = new Conexion().getCone();

            String sql = "SELECT * FROM cliente WHERE codigo_Cliente = ?";

            PreparedStatement ps = coneLocal.prepareStatement(sql);

            ps.setInt(1, codogoCliente);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int codigoCliente = rs.getInt(1);
                String nombreCliente = rs.getString(2);
                String telefono = rs.getString(3);
                String correo = rs.getString(4);

                c = new Cliente(codigoCliente, nombreCliente, telefono, correo);

            }

        }catch (Exception ex) {
            System.err.println(ex.getMessage());

        }finally {
            if (coneLocal != null) coneLocal.close();
        }
        return c;
    }
}

