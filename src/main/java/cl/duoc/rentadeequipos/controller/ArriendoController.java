package cl.duoc.rentadeequipos.controller;

import cl.duoc.rentadeequipos.model.*;
import cl.duoc.rentadeequipos.repository.ArriendoRepository;
import cl.duoc.rentadeequipos.repository.ClienteRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.skin.ComboBoxListViewSkin;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ArriendoController {

    // ---------- Arriendo ----------
    public TextField textFieldCodigoArriendo;
    public ComboBox<String> comboBoxTipoArriendo;
    public ComboBox<String> comboBoxEstado;
    public TextField textFieldFechaInicio;
    public TextField textFieldFechaTermino;
    public TextField textFieldMarca;
    public TextField textFieldModelo;

    // ---------- Cliente ----------
    public ComboBox<Cliente> comboBoxCliente;
    public TextField textFieldCodigoCliente;
    public TextField textFieldNombreCliente;
    public TextField textFieldTelefono;
    public TextField textFieldCorreo;

    // ---------- Características del equipo ----------
    public TextField textFieldTallaMarco;
    public TextField textFieldTipoBicicleta;
    public TextField textFieldCapacidadKayak;
    public TextField textFieldTipoKayak;
    public TextField textFieldCapacidadCarpas;
    public TextField textFieldCantidadSacos;
    public TextField textFieldClasificacion;

    // ---------- Botones, mensaje y tabla ----------
    public Button buttonGuardar;
    public Button buttonBuscar;
    public Button buttonEditar;
    public Button buttonAvanzar;
    public Button buttonEliminar;
    public Button buttonLimpiar;
    public Label labelMensaje;
    public TableView<Arriendo> tableViewArriendos;
    public TableColumn<Arriendo, String> colCodigoArriendo;
    public TableColumn<Arriendo, String> colCliente;
    public TableColumn<Arriendo, String> colTipo;
    public TableColumn<Arriendo, String> colFechaInicio;
    public TableColumn<Arriendo, String> colFechaTermino;
    public TableColumn<Arriendo, String> colEstado;
    public TableColumn<Arriendo, String> colValor;

    private ArriendoRepository arriendos = new ArriendoRepository();
    private ClienteRepository clientes = new ClienteRepository();

    @FXML
    public void initialize() {
        comboBoxTipoArriendo.getItems().addAll("Bicicleta", "Kayak", "Camping");
        comboBoxTipoArriendo.setOnAction(e -> actualizarCamposTipo());

        // al elegir un cliente que ya existe, se llenan sus datos
        comboBoxCliente.setOnAction(e -> {
            if (comboBoxCliente.getValue() != null) {
                mostrarCliente(comboBoxCliente.getValue());
            }
        });

        // el estado nunca se elige: solo se muestra (se cambia con "Avanzar estado")
        comboBoxEstado.getItems().addAll(Arriendo.ESTADOS);

        configurarColumnas();
        tableViewArriendos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                cargarFormulario(nuevo);
            }
            actualizarBotones();
            if (estaEnUltimoEstado()) {
                mensaje("Este arriendo está en el último estado: no se puede editar ni eliminar.");
            }
        });

        cargarClientes();
        listar();
        limpiarFormulario();
        actualizarBotones();
    }

    // =====================================================================
    //  LISTAR, GUARDAR, EDITAR, ELIMINAR, AVANZAR ESTADO
    // =====================================================================

    public void listar() {
        try {
            tableViewArriendos.setItems(FXCollections.observableArrayList(arriendos.obtenerArriendos()));
        } catch (Exception e) {
            mensaje("Error al listar los arriendos: " + e.getMessage());
        }
    }

    @FXML
    public void guardar() {
        try {
            Cliente cliente = leerCliente();
            String codigo = texto(textFieldCodigoArriendo, "el código del arriendo", 10);
            Arriendo a = leerArriendo(codigo, cliente);
            a.setEstado(Arriendo.ESTADOS.get(0));   // R1: un arriendo nuevo siempre parte en el primer estado

            if (arriendos.obtenerArriendo(codigo) != null) {
                mensaje("Ya existe un arriendo con el código " + codigo + ".");
                return;
            }
            guardarClienteSiNoExiste(cliente);
            if (arriendos.registrarArriendo(a)) {
                limpiar();
                listar();
                mensaje("Arriendo guardado.");
            } else {
                mensaje("No se pudo guardar el arriendo.");
            }
        } catch (Exception e) {
            mensaje(e.getMessage());
        }
    }

    @FXML
    public void editar() {
        try {
            Arriendo seleccionado = tableViewArriendos.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mensaje("Seleccione un arriendo de la tabla.");
                return;
            }
            // R1: se revisa el estado real en la base de datos (por si la pantalla estaba desactualizada)
            Arriendo actual = arriendos.obtenerArriendo(seleccionado.getCodigoArriendo());
            if (actual == null) {
                mensaje("El arriendo ya no existe.");
                listar();
                return;
            }
            if (Arriendo.esEstadoFinal(actual.getEstado())) {
                recargar(actual.getCodigoArriendo());
                mensaje("Un arriendo en estado " + actual.getEstado() + " no se puede editar.");
                return;
            }

            Cliente cliente = leerCliente();
            Arriendo editado = leerArriendo(actual.getCodigoArriendo(), cliente);
            editado.setEstado(actual.getEstado());   // R1: editar NO cambia el estado

            guardarClienteSiNoExiste(cliente);
            if (arriendos.modificarArriendo(editado)) {
                recargar(editado.getCodigoArriendo());
                mensaje("Arriendo editado.");
            } else {
                mensaje("No se pudo editar el arriendo.");
            }
        } catch (Exception e) {
            mensaje(e.getMessage());
        }
    }

    @FXML
    public void eliminar() {
        try {
            Arriendo seleccionado = tableViewArriendos.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mensaje("Seleccione un arriendo de la tabla.");
                return;
            }
            // R1: se revisa el estado real en la base de datos
            Arriendo actual = arriendos.obtenerArriendo(seleccionado.getCodigoArriendo());
            if (actual == null) {
                mensaje("El arriendo ya no existe.");
                listar();
                return;
            }
            if (Arriendo.esEstadoFinal(actual.getEstado())) {
                recargar(actual.getCodigoArriendo());
                mensaje("Un arriendo en estado " + actual.getEstado() + " no se puede eliminar.");
                return;
            }

            if (arriendos.eliminarArriendo(actual.getCodigoArriendo())) {
                limpiar();
                listar();
                mensaje("Arriendo eliminado.");
            } else {
                mensaje("No se pudo eliminar el arriendo.");
            }
        } catch (Exception e) {
            mensaje(e.getMessage());
        }
    }

    @FXML
    public void avanzarEstado() {
        try {
            Arriendo seleccionado = tableViewArriendos.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mensaje("Seleccione un arriendo de la tabla.");
                return;
            }
            // R1: se toma el estado real de la base de datos y solo se pasa al siguiente
            Arriendo actual = arriendos.obtenerArriendo(seleccionado.getCodigoArriendo());
            if (actual == null) {
                mensaje("El arriendo ya no existe.");
                listar();
                return;
            }
            String siguiente = Arriendo.siguienteEstado(actual.getEstado());
            if (siguiente == null) {
                recargar(actual.getCodigoArriendo());
                mensaje("El arriendo ya está en el último estado (" + actual.getEstado() + ").");
                return;
            }

            if (arriendos.avanzarEstado(actual.getCodigoArriendo(), actual.getEstado(), siguiente)) {
                recargar(actual.getCodigoArriendo());
                mensaje("Estado actualizado a " + siguiente + ".");
            } else {
                mensaje("No se pudo avanzar el estado.");
            }
        } catch (Exception e) {
            mensaje(e.getMessage());
        }
    }

    @FXML
    public void buscar() {
        try {
            String codigo = textFieldCodigoArriendo.getText().trim();
            if (codigo.isEmpty()) {
                mensaje("Ingrese el código del arriendo a buscar.");
                return;
            }
            if (arriendos.obtenerArriendo(codigo) == null) {
                mensaje("No existe un arriendo con el código " + codigo + ".");
                return;
            }
            recargar(codigo);
            mensaje("Arriendo encontrado.");
        } catch (Exception e) {
            mensaje(e.getMessage());
        }
    }

    @FXML
    public void limpiar() {
        tableViewArriendos.getSelectionModel().clearSelection();
        limpiarFormulario();
        actualizarBotones();
        mensaje("Formulario limpio.");
    }

    // =====================================================================
    //  CLIENTE
    // =====================================================================

    private void cargarClientes() {
        try {
            comboBoxCliente.getItems().setAll(clientes.obtenerClientes());
        } catch (Exception e) {
            mensaje("Error al cargar los clientes: " + e.getMessage());
        }
    }

    // Lee los datos del cliente. Si el código ya existe en la base de datos se usa ese cliente (no se duplica).
    private Cliente leerCliente() throws Exception {
        int codigo = entero(textFieldCodigoCliente, "el código del cliente");
        Cliente existente = clientes.obtenerCliente(codigo);
        if (existente != null) {
            mostrarCliente(existente);
            return existente;
        }
        String nombre = texto(textFieldNombreCliente, "el nombre del cliente", 100);
        String telefono = texto(textFieldTelefono, "el teléfono del cliente", 20);
        String correo = texto(textFieldCorreo, "el correo del cliente", 100);
        return new Cliente(codigo, nombre, telefono, correo);
    }

    // Crea el cliente solo si todavía no existe
    private void guardarClienteSiNoExiste(Cliente c) throws Exception {
        if (clientes.obtenerCliente(c.getCodigoCliente()) == null) {
            if (!clientes.registrarCliente(c)) {
                throw new Exception("No se pudo guardar el cliente.");
            }
            cargarClientes();
        }
    }

    private void mostrarCliente(Cliente c) {
        textFieldCodigoCliente.setText("" + c.getCodigoCliente());
        textFieldNombreCliente.setText(c.getNombreCliente());
        textFieldTelefono.setText(c.getTelefono());
        textFieldCorreo.setText(c.getCorreo());
    }

}
