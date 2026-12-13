package cl.duoc.rentadeequipos;

import cl.duoc.rentadeequipos.model.*;
import cl.duoc.rentadeequipos.repository.ArriendoRepository;
import cl.duoc.rentadeequipos.repository.ClienteRepository;

import java.sql.SQLException;


public class PruebaCliente {

    public static void main(String[] args) throws SQLException {

        ArriendoRepository repo = new ArriendoRepository();

        boolean respuesta = repo.eliminarArriendo("OR-0004");

        if (respuesta) {
            System.out.println("Arriendo eliminado correctamente");
        } else {
            System.out.println("Error al eliminar el arriendo");
        }

    }
}