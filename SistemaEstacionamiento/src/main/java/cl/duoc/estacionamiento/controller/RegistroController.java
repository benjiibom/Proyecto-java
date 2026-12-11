package cl.duoc.estacionamiento.controller;

import cl.duoc.estacionamiento.dao.PersistenciaException;
import cl.duoc.estacionamiento.dao.VehiculoDAO;
import cl.duoc.estacionamiento.model.Automovil;
import cl.duoc.estacionamiento.model.Motocicleta;
import cl.duoc.estacionamiento.model.Vehiculo;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegistroController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtPatente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtHoras;
    @FXML private TextField txtPuertas;
    @FXML private TextField txtCilindrada;
    @FXML private Button btnRegistrar;
    @FXML private Label lblMensaje;

    private VehiculoDAO dao;
    private Vehiculo vehiculoEnEdicion;
    private Vehiculo vehiculoGuardado;
    private boolean guardado;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Automovil.TIPO, Motocicleta.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        actualizarCamposPorTipo();
    }

    public void inicializar(VehiculoDAO dao, Vehiculo vehiculoEnEdicion) {
        this.dao = dao;
        this.vehiculoEnEdicion = vehiculoEnEdicion;
        this.guardado = false;
        this.vehiculoGuardado = null;

        if (vehiculoEnEdicion != null) {
            lblTitulo.setText("Editar vehículo");
            btnRegistrar.setText("Guardar cambios");
            cbTipo.setValue(vehiculoEnEdicion.getTipo());
            cbTipo.setDisable(true);
            txtPatente.setText(vehiculoEnEdicion.getPatente());
            txtMarca.setText(vehiculoEnEdicion.getMarca());
            txtModelo.setText(vehiculoEnEdicion.getModelo());
            txtHoras.setText(String.valueOf(vehiculoEnEdicion.getHorasEstacionamiento()));
            if (vehiculoEnEdicion instanceof Automovil automovil) {
                txtPuertas.setText(String.valueOf(automovil.getCantidadPuertas()));
            } else if (vehiculoEnEdicion instanceof Motocicleta motocicleta) {
                txtCilindrada.setText(String.valueOf(motocicleta.getCilindrada()));
            }
        } else {
            lblTitulo.setText("Registrar vehículo");
            btnRegistrar.setText("Registrar");
            cbTipo.setDisable(false);
        }
        actualizarCamposPorTipo();
    }

    @FXML
    private void onRegistrar() {
        Vehiculo vehiculo;
        try {
            vehiculo = crearVehiculoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (vehiculoEnEdicion == null) {
                dao.insertar(vehiculo);
            } else {
                vehiculo.setId(vehiculoEnEdicion.getId());
                dao.actualizar(vehiculo);
            }
            this.vehiculoGuardado = vehiculo;
            this.guardado = true;
            cerrarVentana();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    public boolean isGuardado() {
        return guardado;
    }

    public Vehiculo getVehiculoGuardado() {
        return vehiculoGuardado;
    }

    private Vehiculo crearVehiculoDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de vehículo");
        }
        String patente = txtPatente.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int horas = leerEntero(txtHoras.getText(), "Las horas de estacionamiento deben ser un número entero");

        if (Automovil.TIPO.equals(tipo)) {
            int puertas = leerEntero(txtPuertas.getText(), "La cantidad de puertas debe ser un número entero");
            return new Automovil(patente, marca, modelo, horas, puertas);
        }
        int cilindrada = leerEntero(txtCilindrada.getText(), "La cilindrada debe ser un número entero");
        return new Motocicleta(patente, marca, modelo, horas, cilindrada);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esAutomovil = Automovil.TIPO.equals(cbTipo.getValue());
        boolean esMotocicleta = Motocicleta.TIPO.equals(cbTipo.getValue());
        txtPuertas.setDisable(!esAutomovil);
        txtCilindrada.setDisable(!esMotocicleta);
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnRegistrar.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: #fbeeee;"
                + " -fx-border-color: #e0a3a3; -fx-text-fill: #8a1f1f;");
        lblMensaje.setText(mensaje);
    }
}
