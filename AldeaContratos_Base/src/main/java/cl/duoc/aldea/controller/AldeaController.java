package cl.duoc.aldea.controller;

import cl.duoc.aldea.dao.ContratoMySQLDAO;
import cl.duoc.aldea.dao.PersistenciaException;
import cl.duoc.aldea.model.Contrato;
import cl.duoc.aldea.model.ContratoConstruccion;
import cl.duoc.aldea.model.ContratoRecoleccion;
import cl.duoc.aldea.repository.ContratoRepository;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

// Controller de la vista aldea-view.fxml: atiende eventos y habla SOLO con el Repository.
// ✔ ENTREGADO: atributos @FXML, columnas, filtro dinámico, limpiar(), resumen y mensajes.
public class AldeaController {

    @FXML private ComboBox<String> tipo;
    @FXML private TextField codigo;
    @FXML private TextField descripcion;
    @FXML private TextField unidades;
    @FXML private TextField recompensaBase;
    @FXML private TextField filtro;
    @FXML private TableView<Contrato> tabla;
    @FXML private TableColumn<Contrato, String> colCodigo;
    @FXML private TableColumn<Contrato, String> colDescripcion;
    @FXML private TableColumn<Contrato, String> colTipo;
    @FXML private TableColumn<Contrato, Integer> colUnidades;
    @FXML private TableColumn<Contrato, Integer> colRecompensa;
    @FXML private TableColumn<Contrato, String> colEstado;
    @FXML private Label mensaje;
    @FXML private Label resumen;

    private final ContratoRepository repositorio = new ContratoRepository(new ContratoMySQLDAO());
    private FilteredList<Contrato> filtrados;

    @FXML
    private void initialize() {
        tipo.getItems().addAll(ContratoRecoleccion.TIPO, ContratoConstruccion.TIPO);

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colUnidades.setCellValueFactory(new PropertyValueFactory<>("unidades"));
        colRecompensa.setCellValueFactory(new PropertyValueFactory<>("recompensa"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        tabla.setPlaceholder(new Label("Aún no hay contratos. ¡Registra el primero!"));
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Contrato c, boolean vacio) {
                super.updateItem(c, vacio);
                getStyleClass().remove("fila-completada");
                if (!vacio && c != null && c.isCompletado()) {
                    getStyleClass().add("fila-completada");
                }
            }
        });

        // Filtro dinámico: la tabla muestra una vista filtrada de la colección observable.
        filtrados = new FilteredList<>(repositorio.getContratos(), c -> true);
        tabla.setItems(filtrados);
        filtro.textProperty().addListener((obs, anterior, texto) -> aplicarFiltro(texto));

        try {
            repositorio.cargar();
            mostrarInfo("Conectado a la aldea. Contratos cargados: " + repositorio.getContratos().size() + ".");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        actualizarResumen();
    }

    private void aplicarFiltro(String texto) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        filtrados.setPredicate(c -> criterio.isEmpty()
                || c.getCodigo().toLowerCase().contains(criterio)
                || c.getDescripcion().toLowerCase().contains(criterio)
                || c.getTipo().toLowerCase().contains(criterio));
    }

    // Botón "Registrar".
    @FXML
    private void registrar() {
        // ✔ EJEMPLO ENTREGADO: validaciones del formulario.
        if (tipo.getValue() == null) {
            mostrarError("Selecciona el tipo de contrato.");
            return;
        }
        if (codigo.getText().isBlank() || descripcion.getText().isBlank()) {
            mostrarError("Código y descripción son obligatorios.");
            return;
        }
        try {
            int u = Integer.parseInt(unidades.getText().trim());
            int b = Integer.parseInt(recompensaBase.getText().trim());
            Contrato nuevo = crearContrato(tipo.getValue(), codigo.getText(), descripcion.getText(), u, b);
            repositorio.registrar(nuevo);
            limpiar();
            mostrarExito("Contrato " + nuevo.getCodigo() + " registrado. Al completarlo paga "
                    + nuevo.calcularRecompensa() + " esmeraldas.");
        } catch (NumberFormatException e) {   // va antes: es hija de IllegalArgumentException
            mostrarError("Unidades y recompensa base deben ser números enteros.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        actualizarResumen();
    }

    // Crea la subclase que corresponde al tipo elegido.
    private Contrato crearContrato(String tipoElegido, String cod, String desc, int u, int b) {
        if (ContratoRecoleccion.TIPO.equals(tipoElegido)) {
            return new ContratoRecoleccion(cod, desc, u, b);
        }
        return new ContratoConstruccion(cod, desc, u, b);
    }

    // Botón "Completar contrato".
    @FXML
    private void completar() {
        Contrato seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un contrato de la tabla.");
            return;
        }
        try {
            repositorio.completar(seleccionado);
            mostrarExito("¡Contrato " + seleccionado.getCodigo() + " completado! +"
                    + seleccionado.calcularRecompensa() + " esmeraldas.");
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        actualizarResumen();
    }

    @FXML
    private void limpiar() {
        tipo.setValue(null);
        codigo.clear();
        descripcion.clear();
        unidades.clear();
        recompensaBase.clear();
        tabla.getSelectionModel().clearSelection();
    }

    private void actualizarResumen() {
        resumen.setText("Contratos: " + repositorio.getContratos().size()
                + "   ·   Pendientes: " + repositorio.contarPendientes()
                + "   ·   Esmeraldas ganadas: " + repositorio.totalEsmeraldasGanadas()
                + "   ·   Por ganar: " + repositorio.totalEsmeraldasPorGanar());
    }

    private void mostrarError(String texto) { mostrar(texto, "msg-error"); }
    private void mostrarExito(String texto) { mostrar(texto, "msg-ok"); }
    private void mostrarInfo(String texto) { mostrar(texto, "msg-info"); }

    private void mostrar(String texto, String estilo) {
        mensaje.setText(texto);
        mensaje.getStyleClass().removeAll("msg-error", "msg-ok", "msg-info");
        mensaje.getStyleClass().add(estilo);
    }
}
