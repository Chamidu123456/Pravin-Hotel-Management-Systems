package lk.ijse.hms77.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import lk.ijse.hms77.db.DBConnection;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ResourceBundle;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class ServiceController implements Initializable {

    private static final String HOME_VIEW = "/views/Home.fxml";

    // ===== SQL: edit table/column names here if your script differs =====
    // Column ORDER in the SELECTs must stay: id, name, type, price, description
    private static final String SELECT_ALL =
        "SELECT service_id, name, type, price, description "
                + "FROM service ORDER BY service_id";
    private static final String SELECT_ONE =
        "SELECT service_id, name, type, price, description "
                + "FROM service WHERE service_id = ?";
    private static final String INSERT =
        "INSERT INTO service (service_id, name, type, price, description) "
                + "VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE =
        "UPDATE service SET name = ?, type = ?, price = ?, description = ? "
                + "WHERE service_id = ?";
    private static final String DELETE =
            "DELETE FROM service WHERE service_id = ?";

    // ===== Header =====
    @FXML private Button mainMenuBtn;

    // ===== Form fields =====
    @FXML private TextField serviceIdTextField;
    @FXML private TextField serviceNameTextField;
    @FXML private TextField serviceTypeTextField;
    @FXML private TextField servicePriceTextField;
    @FXML private TextField serviceDescriptionTextField;

    // ===== Buttons =====
    @FXML private Button serviceSaveBtn;
    @FXML private Button serviceUpdateBtn;
    @FXML private Button serviceDeleteBtn;
    @FXML private Button serviceResetBtn;
    @FXML private Button servicePrintBtn;

    // ===== Table =====
    @FXML private TableView<ServiceRow> tableService;
    @FXML private TableColumn<ServiceRow, String> columnId;
    @FXML private TableColumn<ServiceRow, String> columnName;
    @FXML private TableColumn<ServiceRow, String> columnType;
    @FXML private TableColumn<ServiceRow, Double> columnPrice;
    @FXML private TableColumn<ServiceRow, String> columnDescription;

    private final ObservableList<ServiceRow> services = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        columnId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnName.setCellValueFactory(new PropertyValueFactory<>("name"));
        columnType.setCellValueFactory(new PropertyValueFactory<>("type"));
        columnPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        columnDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        tableService.setItems(services);
        loadServices();
    }

    // ================= Navigation =================

    /** Goes back to the main menu (Home page). */
    @FXML
    private void clickMainMenuBtn(ActionEvent event) {
        try {
            URL resource = getClass().getResource(HOME_VIEW);
            if (resource == null) {
                showAlert(Alert.AlertType.ERROR, "Home page not found: " + HOME_VIEW);
                return;
            }
            Parent root = FXMLLoader.load(resource);
            Stage stage = (Stage) mainMenuBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Pravin Hotel Management System");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Failed to open the main menu: " + e.getMessage());
        }
    }

    // ================= Event handlers =================

    /** Press ENTER in the Service ID field to load that service from the database. */
    @FXML
    private void pressSearchService(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) {
            return;
        }
        String id = serviceIdTextField.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try {
            ServiceRow found = findById(id);
            if (found == null) {
                showAlert(Alert.AlertType.INFORMATION, "No service found with ID: " + id);
                return;
            }
            fillForm(found);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickSaveServiceBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        String id = serviceIdTextField.getText().trim();
        try {
            if (findById(id) != null) {
                showAlert(Alert.AlertType.WARNING, "Service ID already exists.");
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(INSERT)) {
                ps.setString(1, id);
                ps.setString(2, serviceNameTextField.getText().trim());
                ps.setString(3, serviceTypeTextField.getText().trim());
                ps.setDouble(4, Double.parseDouble(servicePriceTextField.getText().trim()));
                ps.setString(5, serviceDescriptionTextField.getText().trim());
                ps.executeUpdate();
            }
            showAlert(Alert.AlertType.INFORMATION, "Service saved successfully.");
            loadServices();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            showAlert(Alert.AlertType.WARNING, "This service ID already exists.");
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickUpdateServiceBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        try (PreparedStatement ps = connection().prepareStatement(UPDATE)) {
            ps.setString(1, serviceNameTextField.getText().trim());
            ps.setString(2, serviceTypeTextField.getText().trim());
            ps.setDouble(3, Double.parseDouble(servicePriceTextField.getText().trim()));
            ps.setString(4, serviceDescriptionTextField.getText().trim());
            ps.setString(5, serviceIdTextField.getText().trim());

            if (ps.executeUpdate() == 0) {
                showAlert(Alert.AlertType.WARNING, "No service found with this ID to update.");
                return;
            }
            showAlert(Alert.AlertType.INFORMATION, "Service updated successfully.");
            loadServices();
            resetForm();
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickDeleteServiceBtn(ActionEvent event) {
        String id = serviceIdTextField.getText().trim();
        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Select a service or enter a service ID to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete service " + id + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(result -> {
            if (result != ButtonType.YES) {
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(DELETE)) {
                ps.setString(1, id);
                if (ps.executeUpdate() == 0) {
                    showAlert(Alert.AlertType.WARNING, "No service found with this ID.");
                    return;
                }
                showAlert(Alert.AlertType.INFORMATION, "Service deleted successfully.");
                loadServices();
                resetForm();
            } catch (SQLIntegrityConstraintViolationException e) {
                showAlert(Alert.AlertType.ERROR,
                        "This service cannot be deleted because it has related records "
                                + "(for example service usage).");
            } catch (SQLException e) {
                showDbError(e);
            }
        });
    }

    @FXML
    private void clickResetServiceBtn(ActionEvent event) {
        resetForm();
    }

    @FXML
    private void clickPrintServiceBtn(ActionEvent event) {
        try{
            Connection conn = DBConnection.getInstance().getConnection();
            InputStream inputStream = getClass().getResourceAsStream("/reports/service.jrxml");
            
            JasperReport jr = JasperCompileManager.compileReport(inputStream);
            
            JasperPrint jp = JasperFillManager.fillReport(jr , null, conn); // (JasperReport, Params, DBConnection)
            
            JasperViewer.viewReport(jp, false);
        }catch(Exception e){
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
    }

    @FXML
    private void clickTableService(MouseEvent event) {
        ServiceRow selected = tableService.getSelectionModel().getSelectedItem();
        if (selected != null) {
            fillForm(selected);
        }
    }

    // ================= Database helpers =================

    private Connection connection() throws SQLException {
        // Shared connection from your DB connection class: do not close it here.
        return DBConnection.getInstance().getConnection();
    }

    private void loadServices() {
        services.clear();
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                services.add(mapRow(rs));
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private ServiceRow findById(String id) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ONE)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Reads by column position, so only the SELECT order matters, not the column names. */
    private ServiceRow mapRow(ResultSet rs) throws SQLException {
        return new ServiceRow(
                rs.getString(1),   // id
                rs.getString(2),   // name
                rs.getString(3),   // type
                rs.getDouble(4),   // price
                rs.getString(5));  // description
    }

    // ================= Form helpers =================

    private void fillForm(ServiceRow row) {
        serviceIdTextField.setText(row.getId());
        serviceNameTextField.setText(row.getName());
        serviceTypeTextField.setText(row.getType());
        servicePriceTextField.setText(String.format("%.2f", row.getPrice()));
        serviceDescriptionTextField.setText(row.getDescription());
    }

    private void resetForm() {
        serviceIdTextField.clear();
        serviceNameTextField.clear();
        serviceTypeTextField.clear();
        servicePriceTextField.clear();
        serviceDescriptionTextField.clear();
        tableService.getSelectionModel().clearSelection();
        serviceIdTextField.requestFocus();
    }

    private boolean validateForm() {
        if (serviceIdTextField.getText().trim().isEmpty()
                || serviceNameTextField.getText().trim().isEmpty()
                || serviceTypeTextField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Service ID, Name and Type are required.");
            return false;
        }
        try {
            double price = Double.parseDouble(servicePriceTextField.getText().trim());
            if (price < 0) {
                showAlert(Alert.AlertType.WARNING, "Service price cannot be negative.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Service price must be a valid number.");
            return false;
        }
        return true;
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.setHeaderText(null);
        alert.show();
    }

    private void showDbError(SQLException e) {
        e.printStackTrace();
        showAlert(Alert.AlertType.ERROR, "Database error: " + e.getMessage());
    }

    // ================= Table row model =================

    public static class ServiceRow {
        private final String id, name, type, description;
        private final double price;

        public ServiceRow(String id, String name, String type, double price, String description) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.price = price;
            this.description = description;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getType() { return type; }
        public double getPrice() { return price; }
        public String getDescription() { return description; }
    }
}