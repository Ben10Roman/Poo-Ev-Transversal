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

    // =====================================================================
    //  FORMULARIO
    // =====================================================================

    // Lee y valida los datos del arriendo (el estado lo pone quien llama)
    private Arriendo leerArriendo(String codigo, Cliente cliente) throws Exception {
        String tipo = comboBoxTipoArriendo.getValue();
        if (tipo == null) {
            throw new Exception("Seleccione el tipo de arriendo.");
        }

        String inicio = texto(textFieldFechaInicio, "la fecha de inicio", 10);
        String termino = texto(textFieldFechaTermino, "la fecha de término", 10);
        try {
            if (LocalDate.parse(termino).isBefore(LocalDate.parse(inicio))) {
                throw new Exception("La fecha de término no puede ser anterior a la de inicio.");
            }
        } catch (DateTimeParseException e) {
            throw new Exception("Las fechas deben tener el formato AAAA-MM-DD.");
        }

        String marca = texto(textFieldMarca, "la marca", 50);
        String modelo = texto(textFieldModelo, "el modelo", 50);

        if (tipo.equals("Bicicleta")) {
            String talla = opcion(textFieldTallaMarco, "la talla del marco", "XS", "S", "M", "L", "XL");
            String tipoBici = opcion(textFieldTipoBicicleta, "el tipo de bicicleta", "montaña", "urbana", "ruta");
            return new ArriendoBicicleta(codigo, cliente, inicio, termino, null, marca, modelo, null, talla, tipoBici);
        }
        if (tipo.equals("Kayak")) {
            int capacidad = entero(textFieldCapacidadKayak, "la capacidad del kayak");
            if (capacidad != 1 && capacidad != 2) {
                throw new Exception("La capacidad del kayak debe ser 1 o 2 personas.");
            }
            String tipoKayak = opcion(textFieldTipoKayak, "el tipo de kayak", "recreativo", "travesía");
            return new ArriendoKayak(codigo, cliente, inicio, termino, null, marca, modelo, null, capacidad, tipoKayak);
        }
        int carpas = entero(textFieldCapacidadCarpas, "la capacidad de carpas");
        if (carpas != 2 && carpas != 4 && carpas != 6) {
            throw new Exception("La capacidad de la carpa debe ser 2, 4 o 6 personas.");
        }
        int sacos = entero(textFieldCantidadSacos, "la cantidad de sacos");
        if (sacos < 0 || sacos > 6) {
            throw new Exception("La cantidad de sacos de dormir debe estar entre 0 y 6.");
        }
        String clasificacion = opcion(textFieldClasificacion, "la clasificación", "básico", "premium");
        return new ArriendoCamping(codigo, cliente, inicio, termino, null, marca, modelo, null, carpas, sacos, clasificacion);
    }

    private void cargarFormulario(Arriendo a) {
        textFieldCodigoArriendo.setText(a.getCodigoArriendo());
        comboBoxEstado.setValue(a.getEstado());
        textFieldFechaInicio.setText(a.getFechaInicio());
        textFieldFechaTermino.setText(a.getFechaTermino());
        textFieldMarca.setText(a.getMarca());
        textFieldModelo.setText(a.getModelo());
        comboBoxCliente.setValue(null);
        mostrarCliente(a.getClienteAsociado());

        if (a instanceof ArriendoBicicleta b) {
            comboBoxTipoArriendo.setValue("Bicicleta");
            textFieldTallaMarco.setText(b.getTallaMarco());
            textFieldTipoBicicleta.setText(b.getTipoBicicleta());
        } else if (a instanceof ArriendoKayak k) {
            comboBoxTipoArriendo.setValue("Kayak");
            textFieldCapacidadKayak.setText("" + k.getCapacidad());
            textFieldTipoKayak.setText(k.getTipoKayak());
        } else if (a instanceof ArriendoCamping c) {
            comboBoxTipoArriendo.setValue("Camping");
            textFieldCapacidadCarpas.setText("" + c.getCapacidadCarpas());
            textFieldCantidadSacos.setText("" + c.getCantidadSacos());
            textFieldClasificacion.setText(c.getClasificacion());
        }
    }

    private void limpiarFormulario() {
        textFieldCodigoArriendo.clear();
        textFieldFechaInicio.clear();
        textFieldFechaTermino.clear();
        textFieldMarca.clear();
        textFieldModelo.clear();
        textFieldCodigoCliente.clear();
        textFieldNombreCliente.clear();
        textFieldTelefono.clear();
        textFieldCorreo.clear();
        textFieldTallaMarco.clear();
        textFieldTipoBicicleta.clear();
        textFieldCapacidadKayak.clear();
        textFieldTipoKayak.clear();
        textFieldCapacidadCarpas.clear();
        textFieldCantidadSacos.clear();
        textFieldClasificacion.clear();

        comboBoxCliente.setValue(null);
        comboBoxCliente.setSkin(new ComboBoxListViewSkin<>(comboBoxCliente));
        comboBoxTipoArriendo.setValue(null);
        comboBoxTipoArriendo.setSkin(new ComboBoxListViewSkin<>(comboBoxTipoArriendo));
        comboBoxEstado.setValue(Arriendo.ESTADOS.get(0));   // un arriendo nuevo parte en el primer estado
    }

    // =====================================================================
    //  R1: BLOQUEOS EN LA PANTALLA
    // =====================================================================

    private boolean estaEnUltimoEstado() {
        Arriendo a = tableViewArriendos.getSelectionModel().getSelectedItem();
        return a != null && Arriendo.esEstadoFinal(a.getEstado());
    }

    private void actualizarBotones() {
        Arriendo a = tableViewArriendos.getSelectionModel().getSelectedItem();
        boolean haySeleccion = a != null;
        boolean ultimo = estaEnUltimoEstado();

        buttonGuardar.setDisable(haySeleccion);
        buttonEditar.setDisable(!haySeleccion || ultimo);
        buttonEliminar.setDisable(!haySeleccion || ultimo);
        buttonAvanzar.setDisable(!haySeleccion || Arriendo.siguienteEstado(a.getEstado()) == null);

        // el estado nunca se puede elegir a mano
        comboBoxEstado.setDisable(true);
        // el código del arriendo es la clave: no se cambia al editar
        textFieldCodigoArriendo.setDisable(haySeleccion);

        // en el último estado todo el formulario queda bloqueado
        textFieldFechaInicio.setDisable(ultimo);
        textFieldFechaTermino.setDisable(ultimo);
        textFieldMarca.setDisable(ultimo);
        textFieldModelo.setDisable(ultimo);
        comboBoxTipoArriendo.setDisable(ultimo);
        comboBoxCliente.setDisable(ultimo);
        textFieldCodigoCliente.setDisable(ultimo);
        textFieldNombreCliente.setDisable(ultimo);
        textFieldTelefono.setDisable(ultimo);
        textFieldCorreo.setDisable(ultimo);
        actualizarCamposTipo();
    }

    // Solo se activan los campos del tipo de equipo elegido
    private void actualizarCamposTipo() {
        String tipo = comboBoxTipoArriendo.getValue();
        boolean ultimo = estaEnUltimoEstado();
        boolean bici = "Bicicleta".equals(tipo) && !ultimo;
        boolean kayak = "Kayak".equals(tipo) && !ultimo;
        boolean camping = "Camping".equals(tipo) && !ultimo;

        textFieldTallaMarco.setDisable(!bici);
        textFieldTipoBicicleta.setDisable(!bici);
        textFieldCapacidadKayak.setDisable(!kayak);
        textFieldTipoKayak.setDisable(!kayak);
        textFieldCapacidadCarpas.setDisable(!camping);
        textFieldCantidadSacos.setDisable(!camping);
        textFieldClasificacion.setDisable(!camping);
    }

    // =====================================================================
    //  TABLA Y AUXILIARES
    // =====================================================================

    private void configurarColumnas() {
        colCodigoArriendo.setCellValueFactory(new PropertyValueFactory<>("codigoArriendo"));
        colCliente.setCellValueFactory(fila -> new SimpleStringProperty("" + fila.getValue().getClienteAsociado()));
        colTipo.setCellValueFactory(fila -> new SimpleStringProperty(tipoDe(fila.getValue())));
        colFechaInicio.setCellValueFactory(new PropertyValueFactory<>("fechaInicio"));
        colFechaTermino.setCellValueFactory(new PropertyValueFactory<>("fechaTermino"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(fila -> new SimpleStringProperty(
                String.format("$ %,.0f", Double.parseDouble(fila.getValue().getValor()))));

        // cada estado tiene su color
        colEstado.setCellFactory(columna -> new TableCell<Arriendo, String>() {
            @Override
            protected void updateItem(String estado, boolean vacio) {
                super.updateItem(estado, vacio);
                setText(vacio ? null : estado);
                setStyle("");
                if (!vacio && estado != null) {
                    if (estado.equals("Solicitado")) {
                        setStyle("-fx-background-color: #f3ead2; -fx-text-fill: #6b5518;");   // arena
                    } else if (estado.equals("Preparado")) {
                        setStyle("-fx-background-color: #d6edf0; -fx-text-fill: #145a66;");   // azul laguna
                    } else if (estado.equals("Entregado")) {
                        setStyle("-fx-background-color: #d9ecd6; -fx-text-fill: #25592f;");   // verde bosque
                    } else if (estado.equals("Devuelto")) {
                        setStyle("-fx-background-color: #e4e2da; -fx-text-fill: #4a4a40;");   // piedra (cerrado)
                    }
                }
            }
        });
    }

    // Vuelve a leer la tabla y deja seleccionado el arriendo con ese código
    private void recargar(String codigo) {
        listar();
        for (Arriendo a : tableViewArriendos.getItems()) {
            if (a.getCodigoArriendo().equals(codigo)) {
                tableViewArriendos.getSelectionModel().select(a);
                break;
            }
        }
    }

    private String tipoDe(Arriendo a) {
        if (a instanceof ArriendoBicicleta) {
            return "Bicicleta";
        }
        if (a instanceof ArriendoKayak) {
            return "Kayak";
        }
        return "Camping";
    }

    // Texto obligatorio y con el largo máximo que permite la columna en el SQL
    private String texto(TextField campo, String nombre, int maximo) throws Exception {
        String valor = campo.getText().trim();
        if (valor.isEmpty()) {
            throw new Exception("Ingrese " + nombre + ".");
        }
        if (valor.length() > maximo) {
            throw new Exception("Es demasiado largo: " + nombre + " (máximo " + maximo + " caracteres).");
        }
        return valor;
    }


    // Comprueba que el texto ingresado pertenezca a las opciones permitidas.
    private String opcion(TextField campo, String nombre, String... opciones) throws Exception {
        String valor = texto(campo, nombre, 50);
        for (String permitida : opciones) {
            if (valor.equalsIgnoreCase(permitida)) {
                return permitida;
            }
        }
        throw new Exception("Opción no válida para " + nombre + ". Opciones: " + String.join(", ", opciones) + ".");
    }

    // Número entero (0 o mayor)
    private int entero(TextField campo, String nombre) throws Exception {
        String valor = texto(campo, nombre, 10);
        try {
            int numero = Integer.parseInt(valor);
            if (numero < 0) {
                throw new Exception("El número de " + nombre + " no puede ser negativo.");
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new Exception("Ingrese un número entero en " + nombre + ".");
        }
    }

    private void mensaje(String texto) {
        labelMensaje.setText(texto);
    }
}
