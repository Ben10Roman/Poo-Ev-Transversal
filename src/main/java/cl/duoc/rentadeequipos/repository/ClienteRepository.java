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

