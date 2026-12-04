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

public class InventoryController implements Initializable {

    private static final String HOME_VIEW = "/views/Home.fxml";

    // MySQL error codes for foreign key problems
    private static final int ERR_FK_CHILD_FAILS = 1452;   // staff_id does not exist
    private static final int ERR_FK_PARENT_FAILS = 1451;  // row is referenced elsewhere

    // ===== SQL: edit table/column names here if your script differs =====
    // Column ORDER in the SELECTs must stay: inventory id, staff id, item name, status, quantity
    private static final String SELECT_ALL =
            "SELECT inventory_id, staff_id, item_name, status, quantity "
                    + "FROM inventory ORDER BY inventory_id";
    private static final String SELECT_ONE =
            "SELECT inventory_id, staff_id, item_name, status, quantity "
                    + "FROM inventory WHERE inventory_id = ?";
    private static final String INSERT =
            "INSERT INTO inventory (inventory_id, staff_id, item_name, status, quantity) "
                    + "VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE inventory SET staff_id = ?, item_name = ?, status = ?, quantity = ? "
                    + "WHERE inventory_id = ?";
    private static final String DELETE =
            "DELETE FROM inventory WHERE inventory_id = ?";

    // ===== Header =====
    @FXML private Button mainMenuBtn;

    // ===== Form fields =====
    @FXML private TextField inventoryIdTextField;
    @FXML private TextField staffIdTextField;
    @FXML private TextField itemNameTextField;
    @FXML private TextField staffStatusTextField;     // inventory status
    @FXML private TextField staffQuantityTextField;   // inventory quantity

    // ===== Buttons =====
    @FXML private Button inventorySaveBtn;
    @FXML private Button inventoryUpdateBtn;
    @FXML private Button inventoryDeleteBtn;
    @FXML private Button inventoryResetBtn;
    @FXML private Button inventoryPrintBtn;

    // ===== Table =====
    @FXML private TableView<InventoryRow> tableInventory;
    @FXML private TableColumn<InventoryRow, String> columnInventoryId;
    @FXML private TableColumn<InventoryRow, String> columnStaffId;
    @FXML private TableColumn<InventoryRow, String> columnItemName;
    @FXML private TableColumn<InventoryRow, String> columnStatus;
    @FXML private TableColumn<InventoryRow, Integer> columnQuantity;

    private final ObservableList<InventoryRow> items = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        columnInventoryId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnStaffId.setCellValueFactory(new PropertyValueFactory<>("staffId"));
        columnItemName.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        columnStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        columnQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        tableInventory.setItems(items);
        loadInventory();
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

    /** Press ENTER in the Inventory ID field to load that item from the database. */
    @FXML
    private void pressSearchInventory(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) {
            return;
        }
        String id = inventoryIdTextField.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try {
            InventoryRow found = findById(id);
            if (found == null) {
                showAlert(Alert.AlertType.INFORMATION, "No inventory item found with ID: " + id);
                return;
            }
            fillForm(found);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickSaveInventoryBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        String id = inventoryIdTextField.getText().trim();
        try {
            if (findById(id) != null) {
                showAlert(Alert.AlertType.WARNING, "Inventory ID already exists.");
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(INSERT)) {
                ps.setString(1, id);
                ps.setString(2, staffIdTextField.getText().trim());
                ps.setString(3, itemNameTextField.getText().trim());
                ps.setString(4, staffStatusTextField.getText().trim());
                ps.setInt(5, Integer.parseInt(staffQuantityTextField.getText().trim()));
                ps.executeUpdate();
            }
            showAlert(Alert.AlertType.INFORMATION, "Inventory item saved successfully.");
            loadInventory();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == ERR_FK_CHILD_FAILS) {
                showAlert(Alert.AlertType.WARNING, "Staff ID does not exist. Enter a valid staff ID.");
            } else {
                showAlert(Alert.AlertType.WARNING, "This inventory ID already exists.");
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickUpdateInventoryBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        try (PreparedStatement ps = connection().prepareStatement(UPDATE)) {
            ps.setString(1, staffIdTextField.getText().trim());
            ps.setString(2, itemNameTextField.getText().trim());
            ps.setString(3, staffStatusTextField.getText().trim());
            ps.setInt(4, Integer.parseInt(staffQuantityTextField.getText().trim()));
            ps.setString(5, inventoryIdTextField.getText().trim());

            if (ps.executeUpdate() == 0) {
                showAlert(Alert.AlertType.WARNING, "No inventory item found with this ID to update.");
                return;
            }
            showAlert(Alert.AlertType.INFORMATION, "Inventory item updated successfully.");
            loadInventory();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == ERR_FK_CHILD_FAILS) {
                showAlert(Alert.AlertType.WARNING, "Staff ID does not exist. Enter a valid staff ID.");
            } else {
                showDbError(e);
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickDeleteInventoryBtn(ActionEvent event) {
        String id = inventoryIdTextField.getText().trim();
        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Select an item or enter an inventory ID to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete inventory item " + id + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(result -> {
            if (result != ButtonType.YES) {
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(DELETE)) {
                ps.setString(1, id);
                if (ps.executeUpdate() == 0) {
                    showAlert(Alert.AlertType.WARNING, "No inventory item found with this ID.");
                    return;
                }
                showAlert(Alert.AlertType.INFORMATION, "Inventory item deleted successfully.");
                loadInventory();
                resetForm();
            } catch (SQLIntegrityConstraintViolationException e) {
                showAlert(Alert.AlertType.ERROR,
                        "This item cannot be deleted because it has related records.");
            } catch (SQLException e) {
                showDbError(e);
            }
        });
    }

    @FXML
    private void clickResetInventoryBtn(ActionEvent event) {
        resetForm();
    }

    @FXML
    private void clickPrintInventoryBtn(ActionEvent event) {
        try{
            Connection conn = DBConnection.getInstance().getConnection();
            InputStream inputStream = getClass().getResourceAsStream("/reports/inventory.jrxml");
            
            JasperReport jr = JasperCompileManager.compileReport(inputStream);
            
            JasperPrint jp = JasperFillManager.fillReport(jr , null, conn); // (JasperReport, Params, DBConnection)
            
            JasperViewer.viewReport(jp, false);
        }catch(Exception e){
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
       
    }

    @FXML
    private void clickTableInventory(MouseEvent event) {
        InventoryRow selected = tableInventory.getSelectionModel().getSelectedItem();
        if (selected != null) {
            fillForm(selected);
        }
    }

    // ================= Database helpers =================

    private Connection connection() throws SQLException {
        // Shared connection from your DB connection class: do not close it here.
        return DBConnection.getInstance().getConnection();
    }

    private void loadInventory() {
        items.clear();
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapRow(rs));
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private InventoryRow findById(String id) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ONE)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Reads by column position, so only the SELECT order matters, not the column names. */
    private InventoryRow mapRow(ResultSet rs) throws SQLException {
        return new InventoryRow(
                rs.getString(1),   // inventory id
                rs.getString(2),   // staff id
                rs.getString(3),   // item name
                rs.getString(4),   // status
                rs.getInt(5));     // quantity
    }

    // ================= Form helpers =================

    private void fillForm(InventoryRow row) {
        inventoryIdTextField.setText(row.getId());
        staffIdTextField.setText(row.getStaffId());
        itemNameTextField.setText(row.getItemName());
        staffStatusTextField.setText(row.getStatus());
        staffQuantityTextField.setText(String.valueOf(row.getQuantity()));
    }

    private void resetForm() {
        inventoryIdTextField.clear();
        staffIdTextField.clear();
        itemNameTextField.clear();
        staffStatusTextField.clear();
        staffQuantityTextField.clear();
        tableInventory.getSelectionModel().clearSelection();
        inventoryIdTextField.requestFocus();
    }

    private boolean validateForm() {
        if (inventoryIdTextField.getText().trim().isEmpty()
                || staffIdTextField.getText().trim().isEmpty()
                || itemNameTextField.getText().trim().isEmpty()
                || staffStatusTextField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Inventory ID, Staff ID, Item Name and Status are required.");
            return false;
        }
        try {
            int quantity = Integer.parseInt(staffQuantityTextField.getText().trim());
            if (quantity < 0) {
                showAlert(Alert.AlertType.WARNING, "Quantity cannot be negative.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Quantity must be a whole number.");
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

    public static class InventoryRow {
        private final String id, staffId, itemName, status;
        private final int quantity;

        public InventoryRow(String id, String staffId, String itemName,
                            String status, int quantity) {
            this.id = id;
            this.staffId = staffId;
            this.itemName = itemName;
            this.status = status;
            this.quantity = quantity;
        }

        public String getId() { return id; }
        public String getStaffId() { return staffId; }
        public String getItemName() { return itemName; }
        public String getStatus() { return status; }
        public int getQuantity() { return quantity; }
    }
}