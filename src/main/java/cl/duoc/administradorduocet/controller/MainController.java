package cl.duoc.administradorduocet.controller;

import cl.duoc.administradorduocet.dao.MySqlComputadorDAO;
import cl.duoc.administradorduocet.dao.PersistenciaException;
import cl.duoc.administradorduocet.model.Computador;
import cl.duoc.administradorduocet.model.ComputadorAdministrativo;
import cl.duoc.administradorduocet.model.ComputadorLaboratorio;
import cl.duoc.administradorduocet.model.MotivoBloqueo;
import cl.duoc.administradorduocet.repository.ComputadorRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class MainController {
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtUbicacion;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtAtributoExtra;
    @FXML
    private CheckBox chkBloqueado;
    @FXML
    private ComboBox<String> cmbMotivo;
    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<String> cmbFiltroMotivo;
    @FXML
    private Button btnAgregar;
    @FXML
    private Button btnActualizar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnLimpiar;
    @FXML
    private Label lblEstado;
    @FXML
    private TableView<Computador> tblComputadores;
    @FXML
    private TableColumn<Computador, Integer> colId;
    @FXML
    private TableColumn<Computador, String> colCodigo;
    @FXML
    private TableColumn<Computador, String> colUbicacion;
    @FXML
    private TableColumn<Computador, String> colTipo;
    @FXML
    private TableColumn<Computador, String> colEstado;
    @FXML
    private TableColumn<Computador, String> colMotivo;

    private ComputadorRepository repository;
    private ObservableList<Computador> datosObservables;
    private FilteredList<Computador> datosFiltrados;
    private Computador seleccionado;

    @FXML
    public void initialize() {
        this.repository = new ComputadorRepository(new MySqlComputadorDAO());
        this.datosObservables = FXCollections.observableArrayList();
        this.datosFiltrados = new FilteredList<>(datosObservables, item -> true);

        cmbTipo.setItems(FXCollections.observableArrayList("LABORATORIO", "ADMINISTRATIVO"));
        cmbTipo.getSelectionModel().selectFirst();

        cmbMotivo.setItems(FXCollections.observableArrayList(
                MotivoBloqueo.USO_DE_IA.getEtiqueta(),
                MotivoBloqueo.PAGINA_NO_SOLICITADA.getEtiqueta()
        ));
        cmbMotivo.getSelectionModel().selectFirst();

        cmbFiltroMotivo.setItems(FXCollections.observableArrayList(
                "TODOS",
                MotivoBloqueo.USO_DE_IA.getEtiqueta(),
                MotivoBloqueo.PAGINA_NO_SOLICITADA.getEtiqueta()
        ));
        cmbFiltroMotivo.getSelectionModel().selectFirst();

        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()).asObject());
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colUbicacion.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUbicacion()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoComputador()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstadoTexto()));
        colMotivo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMotivoTexto()));

        tblComputadores.setItems(datosFiltrados);
        tblComputadores.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> cargarSeleccion(newVal));

        cmbTipo.valueProperty().addListener((obs, oldVal, nuevoTipo) -> actualizarControlesBloqueo());
        chkBloqueado.selectedProperty().addListener((obs, oldVal, bloqueado) -> actualizarControlesBloqueo());
        txtBuscar.textProperty().addListener((obs, oldVal, nuevoTexto) -> aplicarFiltros());
        cmbFiltroMotivo.valueProperty().addListener((obs, oldVal, nuevoMotivo) -> aplicarFiltros());

        actualizarControlesBloqueo();
        refrescarTabla();
    }

    @FXML
    private void onAgregar() {
        Computador nuevo = construirComputador(0);
        if (nuevo == null) {
            return;
        }
        try {
            if (repository.agregar(nuevo)) {
                refrescarTabla();
                limpiarFormulario();
                lblEstado.setText("Computador registrado.");
            }
        } catch (PersistenciaException e) {
            mostrarError("Error de persistencia", e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        if (seleccionado == null) {
            mostrarError("Selección requerida", "Selecciona un computador para actualizar.");
            return;
        }
        Computador editado = construirComputador(seleccionado.getId());
        if (editado == null) {
            return;
        }
        try {
            if (repository.editar(editado)) {
                refrescarTabla();
                limpiarFormulario();
                lblEstado.setText("Computador actualizado.");
            }
        } catch (PersistenciaException e) {
            mostrarError("Error de persistencia", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        if (seleccionado == null) {
            mostrarError("Selección requerida", "Selecciona un computador para eliminar.");
            return;
        }
        try {
            if (repository.quitar(seleccionado.getId())) {
                refrescarTabla();
                limpiarFormulario();
                lblEstado.setText("Computador eliminado.");
            }
        } catch (PersistenciaException e) {
            mostrarError("Error de persistencia", e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
        lblEstado.setText("Formulario limpio.");
    }

    private void actualizarControlesBloqueo() {
        boolean esAdministrativo = "ADMINISTRATIVO".equals(cmbTipo.getValue());
        if (esAdministrativo) {
            chkBloqueado.setSelected(false);
            chkBloqueado.setDisable(true);
            cmbMotivo.setDisable(true);
            txtAtributoExtra.setPromptText("Área asignada");
        } else {
            chkBloqueado.setDisable(false);
            cmbMotivo.setDisable(!chkBloqueado.isSelected());
            txtAtributoExtra.setPromptText("Número de sala");
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String motivoFiltro = cmbFiltroMotivo.getValue();

        datosFiltrados.setPredicate(item -> {
            boolean coincideMotivo = true;
            if (motivoFiltro != null && !"TODOS".equals(motivoFiltro)) {
                coincideMotivo = item.isBloqueado() && motivoFiltro.equals(item.getMotivoTexto());
            }
            if (!coincideMotivo) {
                return false;
            }
            if (texto.isEmpty()) {
                return true;
            }
            return item.getCodigo().toLowerCase().contains(texto)
                    || item.getUbicacion().toLowerCase().contains(texto)
                    || item.getTipoComputador().toLowerCase().contains(texto)
                    || item.getEstadoTexto().toLowerCase().contains(texto)
                    || item.getMotivoTexto().toLowerCase().contains(texto);
        });
    }

    private void refrescarTabla() {
        try {
            datosObservables.setAll(repository.obtenerTodos());
            lblEstado.setText("Equipos cargados: " + datosObservables.size());
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar datos", e.getMessage());
        }
    }

    private void cargarSeleccion(Computador item) {
        this.seleccionado = item;
        if (item == null) {
            return;
        }
        txtCodigo.setText(item.getCodigo());
        txtUbicacion.setText(item.getUbicacion());
        cmbTipo.setValue(item.getTipoComputador());

        if (item instanceof ComputadorAdministrativo adm) {
            chkBloqueado.setSelected(false);
            chkBloqueado.setDisable(true);
            cmbMotivo.setDisable(true);
            txtAtributoExtra.setText(adm.getAreaAsignada() == null ? "" : adm.getAreaAsignada());
        } else {
            chkBloqueado.setDisable(false);
            chkBloqueado.setSelected(item.isBloqueado());
            cmbMotivo.setDisable(!item.isBloqueado());
            if (item.isBloqueado() && item.getMotivoBloqueo() != null) {
                cmbMotivo.setValue(item.getMotivoBloqueo().getEtiqueta());
            } else {
                cmbMotivo.getSelectionModel().selectFirst();
            }
            if (item instanceof ComputadorLaboratorio lab) {
                txtAtributoExtra.setText(String.valueOf(lab.getNumeroSala()));
            }
        }
    }

    private void limpiarFormulario() {
        seleccionado = null;
        txtCodigo.clear();
        txtUbicacion.clear();
        txtAtributoExtra.clear();
        cmbTipo.getSelectionModel().selectFirst();
        chkBloqueado.setSelected(false);
        cmbMotivo.getSelectionModel().selectFirst();
        actualizarControlesBloqueo();
        tblComputadores.getSelectionModel().clearSelection();
    }

    private Computador construirComputador(int id) {
        String codigo = txtCodigo.getText().trim();
        String ubicacion = txtUbicacion.getText().trim();
        String tipo = cmbTipo.getValue();
        String extra = txtAtributoExtra.getText().trim();

        if (codigo.isEmpty() || ubicacion.isEmpty() || tipo == null) {
            mostrarError("Validación", "Completa código, ubicación y tipo de computador.");
            return null;
        }

        if ("ADMINISTRATIVO".equals(tipo)) {
            String area = extra.isEmpty() ? "General" : extra;
            return new ComputadorAdministrativo(id, codigo, ubicacion, area);
        }

        boolean bloqueado = chkBloqueado.isSelected();
        MotivoBloqueo motivo = null;
        if (bloqueado) {
            String seleccionMotivo = cmbMotivo.getValue();
            if (seleccionMotivo == null || seleccionMotivo.isBlank()) {
                mostrarError("Validación", "Selecciona un motivo de bloqueo válido.");
                return null;
            }
            motivo = MotivoBloqueo.desdeValor(seleccionMotivo);
        }

        int sala = 101;
        if (!extra.isEmpty()) {
            try {
                sala = Integer.parseInt(extra);
                if (sala <= 0) {
                    mostrarError("Validación", "El número de sala debe ser mayor que cero.");
                    return null;
                }
            } catch (NumberFormatException e) {
                mostrarError("Validación", "Ingresa un número de sala entero válido.");
                return null;
            }
        }
        return new ComputadorLaboratorio(id, codigo, ubicacion, bloqueado, motivo, sala);
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}