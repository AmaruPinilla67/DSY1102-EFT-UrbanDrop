package cl.duoc.sqlexamen;

import cl.duoc.sqlexamen.excepciones.PersistenciaException;
import cl.duoc.sqlexamen.excepciones.ValidacionException;
import cl.duoc.sqlexamen.modelo.*;
import cl.duoc.sqlexamen.servicio.PrendaServicio;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class HelloController {

    @FXML private ComboBox<String> cmbTipoPrenda;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtModelo;
    @FXML private ComboBox<Proveedor> cmbProveedor;
    @FXML private ComboBox<String> cmbTallaOrigen;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private VBox boxSuperior;
    @FXML private TextField txtAnchoPecho;
    @FXML private ComboBox<String> cmbTipoCorte;

    @FXML private VBox boxInferior;
    @FXML private TextField txtCintura;
    @FXML private TextField txtLargoPierna;

    @FXML private TextField txtBuscar;
    @FXML private TableView<PrendaImportada> tblPrendas;
    @FXML private TableColumn<PrendaImportada, String> colCodigo;
    @FXML private TableColumn<PrendaImportada, String> colModelo;
    @FXML private TableColumn<PrendaImportada, String> colTipo;
    @FXML private TableColumn<PrendaImportada, String> colProveedor;
    @FXML private TableColumn<PrendaImportada, String> colTallaOrigen;
    @FXML private TableColumn<PrendaImportada, String> colTallaChile;
    @FXML private TableColumn<PrendaImportada, Number> colPrecioBase;
    @FXML private TableColumn<PrendaImportada, Number> colPrecioFinal;
    @FXML private TableColumn<PrendaImportada, String> colEstado;
    @FXML private Label lblResumen;

    private final PrendaServicio servicio = new PrendaServicio();
    private final ObservableList<PrendaImportada> listaPrendas = FXCollections.observableArrayList();
    private final ObservableList<Proveedor> listaProveedores = FXCollections.observableArrayList();
    private FilteredList<PrendaImportada> prendasFiltradas;

    @FXML
    public void initialize() {
        cmbTipoPrenda.setItems(FXCollections.observableArrayList("PrendaSuperior", "PrendaInferior"));
        cmbTipoPrenda.setValue("PrendaSuperior");

        cmbTallaOrigen.setItems(FXCollections.observableArrayList(PrendaImportada.TALLAS_ORIGEN_VALIDAS));
        cmbTallaOrigen.setValue("L");

        cmbEstado.setItems(FXCollections.observableArrayList(PrendaImportada.ESTADOS_VALIDOS));
        cmbEstado.setValue("En tránsito");

        cmbTipoCorte.setItems(FXCollections.observableArrayList(PrendaSuperior.CORTES_VALIDOS));
        cmbTipoCorte.setValue("Oversize");

        cmbProveedor.setItems(listaProveedores);

        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colModelo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreModelo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoPrenda()));
        colProveedor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProveedor().getNombreMarca()));
        colTallaOrigen.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTallaOrigen()));
        colTallaChile.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().calcularTallaChilena()));
        colPrecioBase.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getPrecioBase()));
        colPrecioFinal.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().calcularPrecioFinal()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));

        prendasFiltradas = new FilteredList<>(listaPrendas, p -> true);
        tblPrendas.setItems(prendasFiltradas);

        cmbTipoPrenda.valueProperty().addListener((obs, viejo, nuevo) -> {
            boolean esSuperior = "PrendaSuperior".equals(nuevo);
            boxSuperior.setVisible(esSuperior);
            boxSuperior.setManaged(esSuperior);
            boxInferior.setVisible(!esSuperior);
            boxInferior.setManaged(!esSuperior);
        });

        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> {
            String filtro = (nuevo == null) ? "" : nuevo.trim().toLowerCase();
            prendasFiltradas.setPredicate(p -> {
                if (filtro.isEmpty()) return true;
                return p.getCodigo().toLowerCase().contains(filtro)
                        || p.getNombreModelo().toLowerCase().contains(filtro)
                        || p.getEstado().toLowerCase().contains(filtro);
            });
            actualizarResumen();
        });

        tblPrendas.getSelectionModel().selectedItemProperty().addListener((obs, viejo, seleccionada) -> {
            if (seleccionada != null) {
                cargarPrendaEnFormulario(seleccionada);
            }
        });

        cargarDatosDesdeBD();
    }

    private void cargarDatosDesdeBD() {
        try {
            listaProveedores.setAll(servicio.obtenerProveedores());
            if (!listaProveedores.isEmpty() && cmbProveedor.getValue() == null) {
                cmbProveedor.setValue(listaProveedores.get(0));
            }
            listaPrendas.setAll(servicio.obtenerInventario());
            actualizarResumen();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void actualizarResumen() {
        lblResumen.setText("Total prendas: " + prendasFiltradas.size());
    }

    private void cargarPrendaEnFormulario(PrendaImportada p) {
        txtCodigo.setText(p.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipoPrenda.setValue(p.getTipoPrenda());
        cmbTipoPrenda.setDisable(true);
        txtModelo.setText(p.getNombreModelo());
        cmbTallaOrigen.setValue(p.getTallaOrigen());
        txtPrecioBase.setText(String.valueOf(p.getPrecioBase()));
        cmbEstado.setValue(p.getEstado());

        for (Proveedor prov : listaProveedores) {
            if (prov.getIdProveedor() == p.getProveedor().getIdProveedor()) {
                cmbProveedor.setValue(prov);
                break;
            }
        }

        if (p instanceof PrendaSuperior) {
            PrendaSuperior sup = (PrendaSuperior) p;
            txtAnchoPecho.setText(String.valueOf(sup.getAnchoPechoCm()));
            cmbTipoCorte.setValue(sup.getTipoCorte());
        } else if (p instanceof PrendaInferior) {
            PrendaInferior inf = (PrendaInferior) p;
            txtCintura.setText(String.valueOf(inf.getCinturaCm()));
            txtLargoPierna.setText(String.valueOf(inf.getLargoPiernaCm()));
        }
    }

    private PrendaImportada construirPrendaDesdeFormulario() throws ValidacionException {
        String codigo = txtCodigo.getText();
        String modelo = txtModelo.getText();
        String tallaOrigen = cmbTallaOrigen.getValue();
        String estado = cmbEstado.getValue();
        Proveedor proveedor = cmbProveedor.getValue();

        int precioBase;
        try {
            precioBase = Integer.parseInt(txtPrecioBase.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El precio base debe ser un número entero.");
        }

        if ("PrendaSuperior".equals(cmbTipoPrenda.getValue())) {
            double anchoPecho;
            try {
                anchoPecho = Double.parseDouble(txtAnchoPecho.getText().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                throw new ValidacionException("El ancho de pecho debe ser un número válido.");
            }
            return new PrendaSuperior(codigo, modelo, tallaOrigen, precioBase, estado, proveedor, anchoPecho, cmbTipoCorte.getValue());
        } else {
            double cintura, largo;
            try {
                cintura = Double.parseDouble(txtCintura.getText().trim().replace(",", "."));
                largo = Double.parseDouble(txtLargoPierna.getText().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                throw new ValidacionException("Cintura y largo de pierna deben ser números válidos.");
            }
            return new PrendaInferior(codigo, modelo, tallaOrigen, precioBase, estado, proveedor, cintura, largo);
        }
    }

    @FXML
    private void onRegistrarPrenda() {
        try {
            PrendaImportada nueva = construirPrendaDesdeFormulario();
            servicio.registrarPrenda(nueva);
            cargarDatosDesdeBD();
            onLimpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Prenda registrada correctamente.");
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onActualizarPrenda() {
        if (tblPrendas.getSelectionModel().getSelectedItem() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione una prenda de la tabla.");
            return;
        }
        try {
            PrendaImportada editada = construirPrendaDesdeFormulario();
            servicio.actualizarPrenda(editada);
            cargarDatosDesdeBD();
            onLimpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Prenda actualizada correctamente.");
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onEliminarPrenda() {
        PrendaImportada seleccionada = tblPrendas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione una prenda de la tabla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar");
        confirmacion.setHeaderText("¿Eliminar prenda " + seleccionada.getCodigo() + "?");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                servicio.eliminarPrenda(seleccionada);
                cargarDatosDesdeBD();
                onLimpiarFormulario();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Prenda eliminada.");
            } catch (ValidacionException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Aviso", e.getMessage());
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }

    @FXML
    private void onLimpiarFormulario() {
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        cmbTipoPrenda.setDisable(false);
        txtModelo.clear();
        txtPrecioBase.clear();
        txtAnchoPecho.clear();
        txtCintura.clear();
        txtLargoPierna.clear();
        cmbEstado.setValue("En tránsito");
        tblPrendas.getSelectionModel().clearSelection();
    }

    @FXML
    private void onRefrescarTodo() {
        txtBuscar.clear();
        cargarDatosDesdeBD();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}