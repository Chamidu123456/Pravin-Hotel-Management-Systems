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

public class PaymentController implements Initializable {

    private static final String HOME_VIEW = "/views/Home.fxml";

    // MySQL error code: a foreign key value (reservation/staff) does not exist
    private static final int ERR_FK_CHILD_FAILS = 1452;

    // ===== SQL: edit table/column names here if your script differs =====
    // Column ORDER in the SELECTs must stay:
    // payment id, reservation id, staff id, amount, status, method, date
    private static final String SELECT_ALL =
            "SELECT payment_id, reservation_id, staff_id, amount, status, "
                    + "method, payment_date "
                    + "FROM payment ORDER BY payment_id";
    private static final String SELECT_ONE =
            "SELECT payment_id, reservation_id, staff_id, amount, status, "
                    + "method, payment_date "
                    + "FROM payment WHERE payment_id = ?";
    private static final String INSERT =
            "INSERT INTO payment (payment_id, reservation_id, staff_id, amount, "
                    + "status, method, payment_date) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE payment SET reservation_id = ?, staff_id = ?, amount = ?, "
                    + "status = ?, method = ?, payment_date = ? "
                    + "WHERE payment_id = ?";
    private static final String DELETE =
            "DELETE FROM payment WHERE payment_id = ?";

    // ===== Header =====
    @FXML private Button mainMenuBtn;

    // ===== Form fields =====
    @FXML private TextField paymentIdTextField;
    @FXML private TextField reservationIdTextField;
    @FXML private TextField staffIdTextField1;
    @FXML private TextField paymentAmountTextField;
    @FXML private TextField paymentStatusTextField;
    @FXML private TextField paymentMethodTextField;
    @FXML private TextField paymentDateTextField;

    // ===== Buttons =====
    @FXML private Button paymentSaveBtn;
    @FXML private Button paymentUpdateBtn;
    @FXML private Button paymentDeleteBtn;
    @FXML private Button paymentResetBtn;
    @FXML private Button paymentPrintBtn;

    // ===== Table =====
    @FXML private TableView<PaymentRow> tablePayment;
    @FXML private TableColumn<PaymentRow, String> columnPaymentId;
    @FXML private TableColumn<PaymentRow, String> columnReservationId;
    @FXML private TableColumn<PaymentRow, String> columnStaffId;
    @FXML private TableColumn<PaymentRow, Double> columnAmount;
    @FXML private TableColumn<PaymentRow, String> columnStatus;
    @FXML private TableColumn<PaymentRow, String> columnMethod;
    @FXML private TableColumn<PaymentRow, String> columnDate;

    private final ObservableList<PaymentRow> payments = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        columnPaymentId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnReservationId.setCellValueFactory(new PropertyValueFactory<>("reservationId"));
        columnStaffId.setCellValueFactory(new PropertyValueFactory<>("staffId"));
        columnAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        columnStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        columnMethod.setCellValueFactory(new PropertyValueFactory<>("method"));
        columnDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        tablePayment.setItems(payments);
        loadPayments();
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

    /** Press ENTER in the Payment ID field to load that payment from the database. */
    @FXML
    private void pressSearchPayment(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) {
            return;
        }
        String id = paymentIdTextField.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try {
            PaymentRow found = findById(id);
            if (found == null) {
                showAlert(Alert.AlertType.INFORMATION, "No payment found with ID: " + id);
                return;
            }
            fillForm(found);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickSavePaymentBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        String id = paymentIdTextField.getText().trim();
        try {
            if (findById(id) != null) {
                showAlert(Alert.AlertType.WARNING, "Payment ID already exists.");
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(INSERT)) {
                ps.setString(1, id);
                ps.setString(2, reservationIdTextField.getText().trim());
                ps.setString(3, staffIdTextField1.getText().trim());
                ps.setDouble(4, Double.parseDouble(paymentAmountTextField.getText().trim()));
                ps.setString(5, paymentStatusTextField.getText().trim());
                ps.setString(6, paymentMethodTextField.getText().trim());
                ps.setDate(7, Date.valueOf(LocalDate.parse(paymentDateTextField.getText().trim())));
                ps.executeUpdate();
            }
            showAlert(Alert.AlertType.INFORMATION, "Payment saved successfully.");
            loadPayments();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == ERR_FK_CHILD_FAILS) {
                showAlert(Alert.AlertType.WARNING,
                        "Reservation ID or Staff ID does not exist. Add them first on their pages.");
            } else {
                showAlert(Alert.AlertType.WARNING, "This payment ID already exists.");
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickUpdatePaymentBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        try (PreparedStatement ps = connection().prepareStatement(UPDATE)) {
            ps.setString(1, reservationIdTextField.getText().trim());
            ps.setString(2, staffIdTextField1.getText().trim());
            ps.setDouble(3, Double.parseDouble(paymentAmountTextField.getText().trim()));
            ps.setString(4, paymentStatusTextField.getText().trim());
            ps.setString(5, paymentMethodTextField.getText().trim());
            ps.setDate(6, Date.valueOf(LocalDate.parse(paymentDateTextField.getText().trim())));
            ps.setString(7, paymentIdTextField.getText().trim());

            if (ps.executeUpdate() == 0) {
                showAlert(Alert.AlertType.WARNING, "No payment found with this ID to update.");
                return;
            }
            showAlert(Alert.AlertType.INFORMATION, "Payment updated successfully.");
            loadPayments();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == ERR_FK_CHILD_FAILS) {
                showAlert(Alert.AlertType.WARNING,
                        "Reservation ID or Staff ID does not exist. Add them first on their pages.");
            } else {
                showDbError(e);
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickDeletePaymentBtn(ActionEvent event) {
        String id = paymentIdTextField.getText().trim();
        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Select a payment or enter a payment ID to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete payment " + id + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(result -> {
            if (result != ButtonType.YES) {
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(DELETE)) {
                ps.setString(1, id);
                if (ps.executeUpdate() == 0) {
                    showAlert(Alert.AlertType.WARNING, "No payment found with this ID.");
                    return;
                }
                showAlert(Alert.AlertType.INFORMATION, "Payment deleted successfully.");
                loadPayments();
                resetForm();
            } catch (SQLIntegrityConstraintViolationException e) {
                showAlert(Alert.AlertType.ERROR,
                        "This payment cannot be deleted because it has related records "
                                + "(for example invoices).");
            } catch (SQLException e) {
                showDbError(e);
            }
        });
    }

    @FXML
    private void clickResetPaymentBtn(ActionEvent event) {
        resetForm();
    }

    @FXML
    private void clickPrintPaymentBtn(ActionEvent event) {
        try{
            Connection conn = DBConnection.getInstance().getConnection();
            InputStream inputStream = getClass().getResourceAsStream("/reports/payment.jrxml");
            
            JasperReport jr = JasperCompileManager.compileReport(inputStream);
            
            JasperPrint jp = JasperFillManager.fillReport(jr , null, conn); // (JasperReport, Params, DBConnection)
            
            JasperViewer.viewReport(jp, false);
        }catch(Exception e){
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
    }

    @FXML
    private void clickTablePayment(MouseEvent event) {
        PaymentRow selected = tablePayment.getSelectionModel().getSelectedItem();
        if (selected != null) {
            fillForm(selected);
        }
    }

    // ================= Database helpers =================

    private Connection connection() throws SQLException {
        // Shared connection from your DB connection class: do not close it here.
        return DBConnection.getInstance().getConnection();
    }

    private void loadPayments() {
        payments.clear();
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                payments.add(mapRow(rs));
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private PaymentRow findById(String id) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ONE)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Reads by column position, so only the SELECT order matters, not the column names. */
    private PaymentRow mapRow(ResultSet rs) throws SQLException {
        Date date = rs.getDate(7);
        return new PaymentRow(
                rs.getString(1),                    // payment id
                rs.getString(2),                    // reservation id
                rs.getString(3),                    // staff id
                rs.getDouble(4),                    // amount
                rs.getString(5),                    // status
                rs.getString(6),                    // method
                date == null ? "" : date.toString() // date (yyyy-MM-dd)
        );
    }

    // ================= Form helpers =================

    private void fillForm(PaymentRow row) {
        paymentIdTextField.setText(row.getId());
        reservationIdTextField.setText(row.getReservationId());
        staffIdTextField1.setText(row.getStaffId());
        paymentAmountTextField.setText(String.format("%.2f", row.getAmount()));
        paymentStatusTextField.setText(row.getStatus());
        paymentMethodTextField.setText(row.getMethod());
        paymentDateTextField.setText(row.getDate());
    }

    private void resetForm() {
        paymentIdTextField.clear();
        reservationIdTextField.clear();
        staffIdTextField1.clear();
        paymentAmountTextField.clear();
        paymentStatusTextField.clear();
        paymentMethodTextField.clear();
        paymentDateTextField.clear();
        tablePayment.getSelectionModel().clearSelection();
        paymentIdTextField.requestFocus();
    }

    private boolean validateForm() {
        if (paymentIdTextField.getText().trim().isEmpty()
                || reservationIdTextField.getText().trim().isEmpty()
                || staffIdTextField1.getText().trim().isEmpty()
                || paymentStatusTextField.getText().trim().isEmpty()
                || paymentMethodTextField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Payment ID, Reservation ID, Staff ID, Status and Method are required.");
            return false;
        }
        try {
            double amount = Double.parseDouble(paymentAmountTextField.getText().trim());
            if (amount <= 0) {
                showAlert(Alert.AlertType.WARNING, "Payment amount must be greater than zero.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Payment amount must be a valid number.");
            return false;
        }
        try {
            LocalDate.parse(paymentDateTextField.getText().trim());
        } catch (DateTimeParseException e) {
            showAlert(Alert.AlertType.WARNING,
                    "Payment date must be in the format yyyy-MM-dd (for example 2026-12-25).");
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

    public static class PaymentRow {
        private final String id, reservationId, staffId, status, method, date;
        private final double amount;

        public PaymentRow(String id, String reservationId, String staffId, double amount,
                          String status, String method, String date) {
            this.id = id;
            this.reservationId = reservationId;
            this.staffId = staffId;
            this.amount = amount;
            this.status = status;
            this.method = method;
            this.date = date;
        }

        public String getId() { return id; }
        public String getReservationId() { return reservationId; }
        public String getStaffId() { return staffId; }
        public double getAmount() { return amount; }
        public String getStatus() { return status; }
        public String getMethod() { return method; }
        public String getDate() { return date; }
    }
}