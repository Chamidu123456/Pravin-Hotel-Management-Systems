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
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ResourceBundle;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class StaffController implements Initializable {

    private static final String HOME_VIEW = "/views/Home.fxml";

    // ===== SQL: edit table/column names here if your script differs =====
    // Column ORDER in the SELECTs must stay: id, name, phone, email, role, hire date
    private static final String SELECT_ALL =
            "SELECT staff_id, name, phone, email, role, hire_date "
                    + "FROM staff ORDER BY staff_id";
    private static final String SELECT_ONE =
            "SELECT staff_id, name, phone, email, role, hire_date "
                    + "FROM staff WHERE staff_id = ?";
    private static final String INSERT =
            "INSERT INTO staff (staff_id, name, phone, email, role, hire_date) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE staff SET name = ?, phone = ?, email = ?, role = ?, hire_date = ? "
                    + "WHERE staff_id = ?";
    private static final String DELETE =
            "DELETE FROM staff WHERE staff_id = ?";

    // ===== Header =====
    @FXML private Button mainMenuBtn;

    // ===== Form fields =====
    @FXML private TextField staffIdTextField;
    @FXML private TextField staffNameTextField;
    @FXML private TextField staffPhoneTextField;
    @FXML private TextField staffEmailTextField;
    @FXML private TextField staffRoleTextField;
    @FXML private TextField staffHireDateTextField;

    // ===== Buttons =====
    @FXML private Button staffSaveBtn;
    @FXML private Button staffUpdateBtn;
    @FXML private Button staffDeleteBtn;
    @FXML private Button staffResetBtn;
    @FXML private Button staffPrintBtn;

    // ===== Table =====
    @FXML private TableView<StaffRow> tableStaff;
    @FXML private TableColumn<StaffRow, String> columnId;
    @FXML private TableColumn<StaffRow, String> columnName;
    @FXML private TableColumn<StaffRow, Integer> columnPhone;
    @FXML private TableColumn<StaffRow, String> columnEmail;
    @FXML private TableColumn<StaffRow, String> columnRole;
    @FXML private TableColumn<StaffRow, String> columnHireDate;

    private final ObservableList<StaffRow> staffList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        columnId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnName.setCellValueFactory(new PropertyValueFactory<>("name"));
        columnPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        columnEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        columnRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        columnHireDate.setCellValueFactory(new PropertyValueFactory<>("hireDate"));

        tableStaff.setItems(staffList);
        loadStaff();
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

    /** Press ENTER in the Staff ID field to load that staff member from the database. */
    @FXML
    private void pressSearchStaff(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) {
            return;
        }
        String id = staffIdTextField.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try {
            StaffRow found = findById(id);
            if (found == null) {
                showAlert(Alert.AlertType.INFORMATION, "No staff member found with ID: " + id);
                return;
            }
            fillForm(found);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickSaveStaffBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        String id = staffIdTextField.getText().trim();
        try {
            if (findById(id) != null) {
                showAlert(Alert.AlertType.WARNING, "Staff ID already exists.");
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(INSERT)) {
                ps.setString(1, id);
                ps.setString(2, staffNameTextField.getText().trim());
                ps.setInt(3, Integer.parseInt(staffPhoneTextField.getText().trim()));
                ps.setString(4, staffEmailTextField.getText().trim());
                ps.setString(5, staffRoleTextField.getText().trim());
                ps.setDate(6, Date.valueOf(LocalDate.parse(staffHireDateTextField.getText().trim())));
                ps.executeUpdate();
            }
            showAlert(Alert.AlertType.INFORMATION, "Staff member saved successfully.");
            loadStaff();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            showAlert(Alert.AlertType.WARNING, "This staff ID, phone or email already exists.");
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickUpdateStaffBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        try (PreparedStatement ps = connection().prepareStatement(UPDATE)) {
            ps.setString(1, staffNameTextField.getText().trim());
            ps.setString(2, staffPhoneTextField.getText().trim());
            ps.setString(3, staffEmailTextField.getText().trim());
            ps.setString(4, staffRoleTextField.getText().trim());
            ps.setDate(5, Date.valueOf(LocalDate.parse(staffHireDateTextField.getText().trim())));
            ps.setString(6, staffIdTextField.getText().trim());

            if (ps.executeUpdate() == 0) {
                showAlert(Alert.AlertType.WARNING, "No staff member found with this ID to update.");
                return;
            }
            showAlert(Alert.AlertType.INFORMATION, "Staff member updated successfully.");
            loadStaff();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            showAlert(Alert.AlertType.WARNING, "This phone or email is already used by another staff member.");
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickDeleteStaffBtn(ActionEvent event) {
        String id = staffIdTextField.getText().trim();
        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Select a staff member or enter a staff ID to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete staff member " + id + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(result -> {
            if (result != ButtonType.YES) {
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(DELETE)) {
                ps.setString(1, id);
                if (ps.executeUpdate() == 0) {
                    showAlert(Alert.AlertType.WARNING, "No staff member found with this ID.");
                    return;
                }
                showAlert(Alert.AlertType.INFORMATION, "Staff member deleted successfully.");
                loadStaff();
                resetForm();
            } catch (SQLIntegrityConstraintViolationException e) {
                showAlert(Alert.AlertType.ERROR,
                        "This staff member cannot be deleted because they have related records "
                                + "(for example reservations or service usage).");
            } catch (SQLException e) {
                showDbError(e);
            }
        });
    }

    @FXML
    private void clickResetStaffBtn(ActionEvent event) {
        resetForm();
    }

    @FXML
    private void clickPrintStaffBtn(ActionEvent event) {
        try{
            Connection conn = DBConnection.getInstance().getConnection();
            InputStream inputStream = getClass().getResourceAsStream("/reports/staff.jrxml");
            
            JasperReport jr = JasperCompileManager.compileReport(inputStream);
            
            JasperPrint jp = JasperFillManager.fillReport(jr , null, conn); // (JasperReport, Params, DBConnection)
            
            JasperViewer.viewReport(jp, false);
        }catch(Exception e){
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
    }

    @FXML
    private void clickTableStaff(MouseEvent event) {
        StaffRow selected = tableStaff.getSelectionModel().getSelectedItem();
        if (selected != null) {
            fillForm(selected);
        }
    }

    // ================= Database helpers =================

    private Connection connection() throws SQLException {
        // Shared connection from your DB connection class: do not close it here.
        return DBConnection.getInstance().getConnection();
    }

    private void loadStaff() {
        staffList.clear();
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                staffList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private StaffRow findById(String id) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ONE)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Reads by column position, so only the SELECT order matters, not the column names. */
    private StaffRow mapRow(ResultSet rs) throws SQLException {
        return new StaffRow(
                rs.getString(1),   // id
                rs.getString(2),   // name
                rs.getInt(3),   // phone
                rs.getString(4),   // email
                rs.getString(5),   // role
                rs.getString(6));  // hire date (yyyy-MM-dd)
    }

    // ================= Form helpers =================

    private void fillForm(StaffRow row) {
        staffIdTextField.setText(row.getId());
        staffNameTextField.setText(row.getName());
        staffPhoneTextField.setText(String.valueOf(row.getPhone()));
        staffEmailTextField.setText(row.getEmail());
        staffRoleTextField.setText(row.getRole());
        staffHireDateTextField.setText(row.getHireDate());
    }

    private void resetForm() {
        staffIdTextField.clear();
        staffNameTextField.clear();
        staffPhoneTextField.clear();
        staffEmailTextField.clear();
        staffRoleTextField.clear();
        staffHireDateTextField.clear();
        tableStaff.getSelectionModel().clearSelection();
        staffIdTextField.requestFocus();
    }

    private boolean validateForm() {
        String phone = staffPhoneTextField.getText().trim();
        String email = staffEmailTextField.getText().trim();

        if (staffIdTextField.getText().trim().isEmpty()
                || staffNameTextField.getText().trim().isEmpty()
                || staffRoleTextField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Staff ID, Name and Role are required.");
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
        try {
            LocalDate.parse(staffHireDateTextField.getText().trim());
        } catch (DateTimeParseException e) {
            showAlert(Alert.AlertType.WARNING, "Hire date must be in the format yyyy-MM-dd (for example 2025-03-15).");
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

    public static class StaffRow {
        private final String id, name, email, role, hireDate;
        private final int phone;

        public StaffRow(String id, String name, int phone, String email,
                        String role, String hireDate) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.email = email;
            this.role = role;
            this.hireDate = hireDate;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public int getPhone() { return phone; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
        public String getHireDate() { return hireDate; }
    }
}