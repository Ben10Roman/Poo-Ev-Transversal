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
