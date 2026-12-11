package cl.duoc.estacionamiento.controller;

import cl.duoc.estacionamiento.App;
import cl.duoc.estacionamiento.dao.PersistenciaException;
import cl.duoc.estacionamiento.dao.VehiculoDAO;
import cl.duoc.estacionamiento.dao.VehiculoDAOImpl;
import cl.duoc.estacionamiento.model.Vehiculo;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class MainController {

    private final VehiculoDAO dao = new VehiculoDAOImpl();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, Integer> colId;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colMarca;
    @FXML private TableColumn<Vehiculo, String> colModelo;
    @FXML private TableColumn<Vehiculo, Integer> colHoras;
    @FXML private TableColumn<Vehiculo, String> colTarifa;

    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colHoras.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getHorasEstacionamiento()));
        colTarifa.setCellValueFactory(c ->
                new SimpleStringProperty(formatearTarifa(c.getValue().calcularTarifa())));
        tabla.setPlaceholder(new Label("No hay vehículos registrados en el estacionamiento"));

        cargarTabla();
    }

    @FXML
    private void onAbrirRegistro() {
        if (!hayDao()) {
            return;
        }
        abrirVentanaFormulario(null);
    }

    @FXML
    private void onEditar() {
        if (!hayDao()) {
            return;
        }
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para editar");
            return;
        }
        abrirVentanaFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para eliminar");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirVentanaFormulario(Vehiculo vehiculoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/registro-view.fxml"));
            Scene scene = new Scene(loader.load());

            RegistroController controller = loader.getController();
            controller.inicializar(dao, vehiculoAEditar);

            Stage stage = new Stage();
            stage.setTitle(vehiculoAEditar == null ? "Registrar vehículo" : "Editar vehículo");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tabla.getScene().getWindow());
            stage.setResizable(false);
            stage.setScene(scene);
            stage.showAndWait();

            if (controller.isGuardado()) {
                cargarTabla();
                Vehiculo guardado = controller.getVehiculoGuardado();
                if (vehiculoAEditar == null) {
                    mostrarExito(describir(guardado) + " registrado correctamente");
                } else {
                    mostrarExito(describir(guardado) + " actualizado correctamente");
                }
            }
        } catch (IOException e) {
            mostrarError("No fue posible abrir la ventana de registro: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de VehiculoDAO asignada en MainController");
            return false;
        }
        return true;
    }

    private String describir(Vehiculo vehiculo) {
        return vehiculo.getPatente() + " (" + vehiculo.getTipo() + ")";
    }

    private String formatearTarifa(double tarifa) {
        return String.format(LOCALE_CL, "$%,.0f", tarifa);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
