package lk.ijse.hms77.controller;

import java.io.IOException;
import java.io.InputStream;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import lk.ijse.hms77.db.DBConnection;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ResourceBundle;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class CustomerController implements Initializable {
    
    private static final String HOME_VIEW = "/views/Home.fxml";

    // ===== SQL (adjust table/column names here if your script differs) =====
    private static final String SELECT_ALL =
            "SELECT customer_id, name, phone, email, address, nic_number, nic_type "
                    + "FROM customer ORDER BY customer_id";
    private static final String SELECT_ONE =
            "SELECT customer_id, name, phone, email, address, nic_number, nic_type "
                    + "FROM customer WHERE customer_id = ?";
    private static final String INSERT =
            "INSERT INTO customer (customer_id, name, phone, email, address, nic_number, nic_type) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE customer SET name = ?, phone = ?, email = ?, address = ?, "
                    + "nic_number = ?, nic_type = ? WHERE customer_id = ?";
    private static final String DELETE =
            "DELETE FROM customer WHERE customer_id = ?";
    
    // ===== Header =====
    @FXML private Button mainMenuBtn;

    // ===== Form fields =====
    @FXML private TextField customerIdTextField;
    @FXML private TextField customerNameTextField;
    @FXML private TextField customerPhoneTextField;
    @FXML private TextField customerEmailTextField;
    @FXML private TextArea customerAddressTextArea;
    @FXML private TextField customerNicNumberTextField1;
    @FXML private TextField customerNicTypeField;

    // ===== Buttons =====
    @FXML private Button customerSaveBtn;
    @FXML private Button customerUpdateBtn;
    @FXML private Button customerDeleteBtn;
    @FXML private Button customerResetBtn;
    @FXML private Button customerPrintBtn;

    // ===== Table =====
    @FXML private TableView<CustomerRow> tableCustomer;
    @FXML private TableColumn<CustomerRow, String> customerIDCol;
    @FXML private TableColumn<CustomerRow, String> customerNameCol;
    @FXML private TableColumn<CustomerRow, String> customerPhoneCol;
    @FXML private TableColumn<CustomerRow, String> customerEmailCol;
    @FXML private TableColumn<CustomerRow, String> customerAddressCol;
    @FXML private TableColumn<CustomerRow, String> customerNicNumberCol;
    @FXML private TableColumn<CustomerRow, String> customerNicTypeCol;

    private final ObservableList<CustomerRow> customers = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        customerIDCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        customerNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        customerPhoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        customerEmailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        customerAddressCol.setCellValueFactory(new PropertyValueFactory<>("address"));
        customerNicNumberCol.setCellValueFactory(new PropertyValueFactory<>("nicNumber"));
        customerNicTypeCol.setCellValueFactory(new PropertyValueFactory<>("nicType"));

        tableCustomer.setItems(customers);
        loadCustomers();
    }

    // ================= Event handlers =================
    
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

    /** Press ENTER in the Customer ID field to load that customer from the database. */
    @FXML
    private void pressSearchCustomer(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) {
            return;
        }
        String id = customerIdTextField.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try {
            CustomerRow found = findById(id);
            if (found == null) {
                showAlert(Alert.AlertType.INFORMATION, "No customer found with ID: " + id);
                return;
            }
            fillForm(found);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickSaveCustomerBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        String id = customerIdTextField.getText().trim();
        try {
            if (findById(id) != null) {
                showAlert(Alert.AlertType.WARNING, "Customer ID already exists.");
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(INSERT)) {
                ps.setString(1, id);
                ps.setString(2, customerNameTextField.getText().trim());
                ps.setString(3, customerPhoneTextField.getText().trim());
                ps.setString(4, customerEmailTextField.getText().trim());
                ps.setString(5, customerAddressTextArea.getText().trim());
                ps.setString(6, customerNicNumberTextField1.getText().trim());
                ps.setString(7, customerNicTypeField.getText().trim());
                ps.executeUpdate();
            }
            showAlert(Alert.AlertType.INFORMATION, "Customer saved successfully.");
            loadCustomers();
            resetForm();
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickUpdateCustomerBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        try (PreparedStatement ps = connection().prepareStatement(UPDATE)) {
            ps.setString(1, customerNameTextField.getText().trim());
            ps.setString(2, customerPhoneTextField.getText().trim());
            ps.setString(3, customerEmailTextField.getText().trim());
            ps.setString(4, customerAddressTextArea.getText().trim());
            ps.setString(5, customerNicNumberTextField1.getText().trim());
            ps.setString(6, customerNicTypeField.getText().trim());
            ps.setString(7, customerIdTextField.getText().trim());

            if (ps.executeUpdate() == 0) {
                showAlert(Alert.AlertType.WARNING, "No customer found with this ID to update.");
                return;
            }
            showAlert(Alert.AlertType.INFORMATION, "Customer updated successfully.");
            loadCustomers();
            resetForm();
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickDeleteCustomerBtn(ActionEvent event) {
        String id = customerIdTextField.getText().trim();
        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Select a customer or enter a customer ID to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete customer " + id + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(result -> {
            if (result != ButtonType.YES) {
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(DELETE)) {
                ps.setString(1, id);
                if (ps.executeUpdate() == 0) {
                    showAlert(Alert.AlertType.WARNING, "No customer found with this ID.");
                    return;
                }
                showAlert(Alert.AlertType.INFORMATION, "Customer deleted successfully.");
                loadCustomers();
                resetForm();
            } catch (SQLIntegrityConstraintViolationException e) {
                showAlert(Alert.AlertType.ERROR,
                        "This customer cannot be deleted because they have related records "
                                + "(for example reservations or payments).");
            } catch (SQLException e) {
                showDbError(e);
            }
        });
    }

    @FXML
    private void clickResetCustomerBtn(ActionEvent event) {
        resetForm();
    }

    @FXML
    private void clickPrintCustomerBtn(ActionEvent event) {
        try{
            Connection conn = DBConnection.getInstance().getConnection();
            InputStream inputStream = getClass().getResourceAsStream("/reports/customer.jrxml");
            
            JasperReport jr = JasperCompileManager.compileReport(inputStream);
            
            JasperPrint jp = JasperFillManager.fillReport(jr , null, conn); // (JasperReport, Params, DBConnection)
            
            JasperViewer.viewReport(jp, false);
        }catch(Exception e){
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
      
    }

    @FXML
    private void clickTableCustomer(MouseEvent event) {
        CustomerRow selected = tableCustomer.getSelectionModel().getSelectedItem();
        if (selected != null) {
            fillForm(selected);
        }
    }

    // ================= Database helpers =================

    private Connection connection() throws SQLException {
        // Shared connection from your DB connection class: do not close it here.
        return DBConnection.getInstance().getConnection();
    }

    private void loadCustomers() {
        customers.clear();
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                customers.add(mapRow(rs));
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private CustomerRow findById(String id) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ONE)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    private CustomerRow mapRow(ResultSet rs) throws SQLException {
        return new CustomerRow(
                rs.getString("customer_id"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("address"),
                rs.getString("nic_number"),
                rs.getString("nic_type"));
    }

    // ================= Form helpers =================

    private void fillForm(CustomerRow row) {
        customerIdTextField.setText(row.getId());
        customerNameTextField.setText(row.getName());
        customerPhoneTextField.setText(row.getPhone());
        customerEmailTextField.setText(row.getEmail());
        customerAddressTextArea.setText(row.getAddress());
        customerNicNumberTextField1.setText(row.getNicNumber());
        customerNicTypeField.setText(row.getNicType());
    }

    private void resetForm() {
        customerIdTextField.clear();
        customerNameTextField.clear();
        customerPhoneTextField.clear();
        customerEmailTextField.clear();
        customerAddressTextArea.clear();
        customerNicNumberTextField1.clear();
        customerNicTypeField.clear();
        tableCustomer.getSelectionModel().clearSelection();
        customerIdTextField.requestFocus();
    }

    private boolean validateForm() {
        String phone = customerPhoneTextField.getText().trim();
        String email = customerEmailTextField.getText().trim();

        if (customerIdTextField.getText().trim().isEmpty()
                || customerNameTextField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Customer ID and Name are required.");
            return false;
        }
        if (!phone.matches("\\d{10}")) {
            showAlert(Alert.AlertType.WARNING, "Phone number must be 10 digits.");
            return false;
        }
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            showAlert(Alert.AlertType.WARNING, "Invalid email address.");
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

    public static class CustomerRow {
        private final String id, name, phone, email, address, nicNumber, nicType;

        public CustomerRow(String id, String name, String phone, String email,
                           String address, String nicNumber, String nicType) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.email = email;
            this.address = address;
            this.nicNumber = nicNumber;
            this.nicType = nicType;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getPhone() { return phone; }
        public String getEmail() { return email; }
        public String getAddress() { return address; }
        public String getNicNumber() { return nicNumber; }
        public String getNicType() { return nicType; }
    }
}