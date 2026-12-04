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

public class ServiceUsageController implements Initializable {

    private static final String HOME_VIEW = "/views/Home.fxml";

    // MySQL error code: a foreign key value (service/customer/staff) does not exist
    private static final int ERR_FK_CHILD_FAILS = 1452;

    // ===== SQL: edit table/column names here if your script differs =====
    // "usage" is a reserved word in MySQL, so the table name needs backticks.
    // If you renamed the table (for example to service_usage), change only this line.
    private static final String TABLE = "`service_usage`";

    // Column ORDER must stay: usage id, service id, customer id, staff id, quantity, total amount
    private static final String COLUMNS =
            "usage_id, service_id, customer_id, staff_id, quantity, total_amount";

    private static final String SELECT_ALL =
            "SELECT " + COLUMNS + " FROM " + TABLE + " ORDER BY usage_id";
    private static final String SELECT_ONE =
            "SELECT " + COLUMNS + " FROM " + TABLE + " WHERE usage_id = ?";
    private static final String INSERT =
            "INSERT INTO " + TABLE + " (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE " + TABLE + " SET service_id = ?, customer_id = ?, staff_id = ?, "
                    + "quantity = ?, total_amount = ? WHERE usage_id = ?";
    private static final String DELETE =
            "DELETE FROM " + TABLE + " WHERE usage_id = ?";

    // ===== Header =====
    @FXML private Button mainMenuBtn;

    // ===== Form fields =====
    @FXML private TextField serviceUsageIdTextField;
    @FXML private TextField serviceIdTextField;
    @FXML private TextField customerIdTextField;
    @FXML private TextField staffIdTextField;
    @FXML private TextField serviceUsageQuantityTextField;
    @FXML private TextField serviceUsageTotalAmountTextField;

    // ===== Table =====
    @FXML private TableView<ServiceUsageRow> tableServiceUsage;
    @FXML private TableColumn<ServiceUsageRow, String> columnServiceUsageId;
    @FXML private TableColumn<ServiceUsageRow, String> columnServiceId;
    @FXML private TableColumn<ServiceUsageRow, String> columnCustomerId;
    @FXML private TableColumn<ServiceUsageRow, String> columnStaffID;
    @FXML private TableColumn<ServiceUsageRow, Integer> columnQuantity;
    @FXML private TableColumn<ServiceUsageRow, Double> columnTotalAmount;

    private final ObservableList<ServiceUsageRow> usages = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        columnServiceUsageId.setCellValueFactory(new PropertyValueFactory<>("usageId"));
        columnServiceId.setCellValueFactory(new PropertyValueFactory<>("serviceId"));
        columnCustomerId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        columnStaffID.setCellValueFactory(new PropertyValueFactory<>("staffId"));
        columnQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        columnTotalAmount.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));

        tableServiceUsage.setItems(usages);
        loadUsages();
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

    /** Press ENTER in the Service Usage ID field to load that record from the database. */
    @FXML
    private void pressSearchServiceUsage(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) {
            return;
        }
        String id = serviceUsageIdTextField.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try {
            ServiceUsageRow found = findById(id);
            if (found == null) {
                showAlert(Alert.AlertType.INFORMATION, "No service usage found with ID: " + id);
                return;
            }
            fillForm(found);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickSaveServiceUsageBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        String id = serviceUsageIdTextField.getText().trim();
        try {
            if (findById(id) != null) {
                showAlert(Alert.AlertType.WARNING, "Service usage ID already exists.");
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(INSERT)) {
                ps.setString(1, id);
                ps.setString(2, serviceIdTextField.getText().trim());
                ps.setString(3, customerIdTextField.getText().trim());
                ps.setString(4, staffIdTextField.getText().trim());
                ps.setInt(5, Integer.parseInt(serviceUsageQuantityTextField.getText().trim()));
                ps.setDouble(6, Double.parseDouble(serviceUsageTotalAmountTextField.getText().trim()));
                ps.executeUpdate();
            }
            showAlert(Alert.AlertType.INFORMATION, "Service usage saved successfully.");
            loadUsages();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == ERR_FK_CHILD_FAILS) {
                showAlert(Alert.AlertType.WARNING,
                        "Service ID, Customer ID or Staff ID does not exist. Add them first on their pages.");
            } else {
                showAlert(Alert.AlertType.WARNING, "This service usage ID already exists.");
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickUpdateServiceUsageBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        try (PreparedStatement ps = connection().prepareStatement(UPDATE)) {
            ps.setString(1, serviceIdTextField.getText().trim());
            ps.setString(2, customerIdTextField.getText().trim());
            ps.setString(3, staffIdTextField.getText().trim());
            ps.setInt(4, Integer.parseInt(serviceUsageQuantityTextField.getText().trim()));
            ps.setDouble(5, Double.parseDouble(serviceUsageTotalAmountTextField.getText().trim()));
            ps.setString(6, serviceUsageIdTextField.getText().trim());

            if (ps.executeUpdate() == 0) {
                showAlert(Alert.AlertType.WARNING, "No service usage found with this ID to update.");
                return;
            }
            showAlert(Alert.AlertType.INFORMATION, "Service usage updated successfully.");
            loadUsages();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == ERR_FK_CHILD_FAILS) {
                showAlert(Alert.AlertType.WARNING,
                        "Service ID, Customer ID or Staff ID does not exist. Add them first on their pages.");
            } else {
                showDbError(e);
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickDeleteServiceUsageBtn(ActionEvent event) {
        String id = serviceUsageIdTextField.getText().trim();
        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Select a record or enter a service usage ID to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete service usage " + id + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(result -> {
            if (result != ButtonType.YES) {
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(DELETE)) {
                ps.setString(1, id);
                if (ps.executeUpdate() == 0) {
                    showAlert(Alert.AlertType.WARNING, "No service usage found with this ID.");
                    return;
                }
                showAlert(Alert.AlertType.INFORMATION, "Service usage deleted successfully.");
                loadUsages();
                resetForm();
            } catch (SQLIntegrityConstraintViolationException e) {
                showAlert(Alert.AlertType.ERROR,
                        "This record cannot be deleted because it has related records.");
            } catch (SQLException e) {
                showDbError(e);
            }
        });
    }

    @FXML
    private void clickResetServiceUsageBtn(ActionEvent event) {
        resetForm();
    }

    @FXML
    private void clickPrintServiceUsageBtn(ActionEvent event) {
         try{
            Connection conn = DBConnection.getInstance().getConnection();
            InputStream inputStream = getClass().getResourceAsStream("/reports/serviceUsage.jrxml");
            
            JasperReport jr = JasperCompileManager.compileReport(inputStream);
            
            JasperPrint jp = JasperFillManager.fillReport(jr , null, conn); // (JasperReport, Params, DBConnection)
            
            JasperViewer.viewReport(jp, false);
        }catch(Exception e){
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
    }

    @FXML
    private void clickTableServiceUsage(MouseEvent event) {
        ServiceUsageRow selected = tableServiceUsage.getSelectionModel().getSelectedItem();
        if (selected != null) {
            fillForm(selected);
        }
    }

    // ================= Database helpers =================

    private Connection connection() throws SQLException {
        // Shared connection from your DB connection class: do not close it here.
        return DBConnection.getInstance().getConnection();
    }

    private void loadUsages() {
        usages.clear();
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usages.add(mapRow(rs));
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private ServiceUsageRow findById(String id) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ONE)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Reads by column position, so only the SELECT order matters, not the column names. */
    private ServiceUsageRow mapRow(ResultSet rs) throws SQLException {
        return new ServiceUsageRow(
                rs.getString(1),   // usage id
                rs.getString(2),   // service id
                rs.getString(3),   // customer id
                rs.getString(4),   // staff id
                rs.getInt(5),      // quantity
                rs.getDouble(6));  // total amount
    }

    // ================= Form helpers =================

    private void fillForm(ServiceUsageRow row) {
        serviceUsageIdTextField.setText(row.getUsageId());
        serviceIdTextField.setText(row.getServiceId());
        customerIdTextField.setText(row.getCustomerId());
        staffIdTextField.setText(row.getStaffId());
        serviceUsageQuantityTextField.setText(String.valueOf(row.getQuantity()));
        serviceUsageTotalAmountTextField.setText(String.format("%.2f", row.getTotalAmount()));
    }

    private void resetForm() {
        serviceUsageIdTextField.clear();
        serviceIdTextField.clear();
        customerIdTextField.clear();
        staffIdTextField.clear();
        serviceUsageQuantityTextField.clear();
        serviceUsageTotalAmountTextField.clear();
        tableServiceUsage.getSelectionModel().clearSelection();
        serviceUsageIdTextField.requestFocus();
    }

    private boolean validateForm() {
        if (serviceUsageIdTextField.getText().trim().isEmpty()
                || serviceIdTextField.getText().trim().isEmpty()
                || customerIdTextField.getText().trim().isEmpty()
                || staffIdTextField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Service Usage ID, Service ID, Customer ID and Staff ID are required.");
            return false;
        }
        try {
            int quantity = Integer.parseInt(serviceUsageQuantityTextField.getText().trim());
            if (quantity <= 0) {
                showAlert(Alert.AlertType.WARNING, "Quantity must be greater than zero.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Quantity must be a whole number.");
            return false;
        }
        try {
            double total = Double.parseDouble(serviceUsageTotalAmountTextField.getText().trim());
            if (total < 0) {
                showAlert(Alert.AlertType.WARNING, "Total amount cannot be negative.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Total amount must be a valid number.");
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

    public static class ServiceUsageRow {
        private final String usageId, serviceId, customerId, staffId;
        private final int quantity;
        private final double totalAmount;

        public ServiceUsageRow(String usageId, String serviceId, String customerId,
                               String staffId, int quantity, double totalAmount) {
            this.usageId = usageId;
            this.serviceId = serviceId;
            this.customerId = customerId;
            this.staffId = staffId;
            this.quantity = quantity;
            this.totalAmount = totalAmount;
        }

        public String getUsageId() { return usageId; }
        public String getServiceId() { return serviceId; }
        public String getCustomerId() { return customerId; }
        public String getStaffId() { return staffId; }
        public int getQuantity() { return quantity; }
        public double getTotalAmount() { return totalAmount; }
    }
}