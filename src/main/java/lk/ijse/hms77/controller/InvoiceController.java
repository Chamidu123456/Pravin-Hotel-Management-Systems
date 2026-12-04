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

public class InvoiceController implements Initializable {

    private static final String HOME_VIEW = "/views/Home.fxml";

    // MySQL error code: a foreign key value (payment) does not exist
    private static final int ERR_FK_CHILD_FAILS = 1452;

    // ===== SQL: edit table/column names here if your script differs =====
    // Column ORDER in the SELECTs must stay:
    // invoice id, payment id, status, total amount, tax, invoice date
    private static final String SELECT_ALL =
            "SELECT invoice_id, payment_id, status, total_amount, tax, invoice_date "
                    + "FROM invoices ORDER BY invoice_id";
    private static final String SELECT_ONE =
            "SELECT invoice_id, payment_id, status, total_amount, tax, invoice_date "
                    + "FROM invoices WHERE invoice_id = ?";
    private static final String INSERT =
            "INSERT INTO invoices (invoice_id, payment_id, status, total_amount, tax, invoice_date) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE invoices SET payment_id = ?, status = ?, total_amount = ?, tax = ?, "
                    + "invoice_date = ? WHERE invoice_id = ?";
    private static final String DELETE =
            "DELETE FROM invoices WHERE invoice_id = ?";

    // ===== Header =====
    @FXML private Button mainMenuBtn;

    // ===== Form fields =====
    @FXML private TextField invoiceIdTextField;
    @FXML private TextField paymentIdTextField;
    @FXML private TextField statusTextField;
    @FXML private TextField totalAmountTextField;
    @FXML private TextField taxTextField;
    @FXML private TextField invoiceDateTextField;

    // ===== Buttons =====
    @FXML private Button invoiceSaveBtn;
    @FXML private Button invoiceUpdateBtn;
    @FXML private Button invoiceDeleteBtn;
    @FXML private Button invoiceResetBtn;
    @FXML private Button invoicePrintBtn;

    // ===== Table =====
    @FXML private TableView<InvoiceRow> tableInvoice;
    @FXML private TableColumn<InvoiceRow, String> columnInvoiceId;
    @FXML private TableColumn<InvoiceRow, String> columnPaymentId;
    @FXML private TableColumn<InvoiceRow, String> columnStatus;
    @FXML private TableColumn<InvoiceRow, Double> columnTotalAmount;
    @FXML private TableColumn<InvoiceRow, Double> columnTax;
    @FXML private TableColumn<InvoiceRow, String> columnInvoiceDate;

    private final ObservableList<InvoiceRow> invoices = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        columnInvoiceId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnPaymentId.setCellValueFactory(new PropertyValueFactory<>("paymentId"));
        columnStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        columnTotalAmount.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        columnTax.setCellValueFactory(new PropertyValueFactory<>("tax"));
        columnInvoiceDate.setCellValueFactory(new PropertyValueFactory<>("invoiceDate"));

        tableInvoice.setItems(invoices);
        loadInvoices();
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

    /** Press ENTER in the Invoice ID field to load that invoice from the database. */
    @FXML
    private void pressSearchInvoice(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) {
            return;
        }
        String id = invoiceIdTextField.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try {
            InvoiceRow found = findById(id);
            if (found == null) {
                showAlert(Alert.AlertType.INFORMATION, "No invoice found with ID: " + id);
                return;
            }
            fillForm(found);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickSaveInvoiceBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        String id = invoiceIdTextField.getText().trim();
        try {
            if (findById(id) != null) {
                showAlert(Alert.AlertType.WARNING, "Invoice ID already exists.");
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(INSERT)) {
                ps.setString(1, id);
                ps.setString(2, paymentIdTextField.getText().trim());
                ps.setString(3, statusTextField.getText().trim());
                ps.setDouble(4, Double.parseDouble(totalAmountTextField.getText().trim()));
                ps.setDouble(5, Double.parseDouble(taxTextField.getText().trim()));
                ps.setDate(6, Date.valueOf(LocalDate.parse(invoiceDateTextField.getText().trim())));
                ps.executeUpdate();
            }
            showAlert(Alert.AlertType.INFORMATION, "Invoice saved successfully.");
            loadInvoices();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == ERR_FK_CHILD_FAILS) {
                showAlert(Alert.AlertType.WARNING,
                        "Payment ID does not exist. Add the payment first on the Payment page.");
            } else {
                showAlert(Alert.AlertType.WARNING, "This invoice ID already exists.");
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickUpdateInvoiceBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        try (PreparedStatement ps = connection().prepareStatement(UPDATE)) {
            ps.setString(1, paymentIdTextField.getText().trim());
            ps.setString(2, statusTextField.getText().trim());
            ps.setDouble(3, Double.parseDouble(totalAmountTextField.getText().trim()));
            ps.setDouble(4, Double.parseDouble(taxTextField.getText().trim()));
            ps.setDate(5, Date.valueOf(LocalDate.parse(invoiceDateTextField.getText().trim())));
            ps.setString(6, invoiceIdTextField.getText().trim());

            if (ps.executeUpdate() == 0) {
                showAlert(Alert.AlertType.WARNING, "No invoice found with this ID to update.");
                return;
            }
            showAlert(Alert.AlertType.INFORMATION, "Invoice updated successfully.");
            loadInvoices();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == ERR_FK_CHILD_FAILS) {
                showAlert(Alert.AlertType.WARNING,
                        "Payment ID does not exist. Add the payment first on the Payment page.");
            } else {
                showDbError(e);
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickDeleteInvoiceBtn(ActionEvent event) {
        String id = invoiceIdTextField.getText().trim();
        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Select an invoice or enter an invoice ID to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete invoice " + id + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(result -> {
            if (result != ButtonType.YES) {
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(DELETE)) {
                ps.setString(1, id);
                if (ps.executeUpdate() == 0) {
                    showAlert(Alert.AlertType.WARNING, "No invoice found with this ID.");
                    return;
                }
                showAlert(Alert.AlertType.INFORMATION, "Invoice deleted successfully.");
                loadInvoices();
                resetForm();
            } catch (SQLIntegrityConstraintViolationException e) {
                showAlert(Alert.AlertType.ERROR,
                        "This invoice cannot be deleted because it has related records.");
            } catch (SQLException e) {
                showDbError(e);
            }
        });
    }

    @FXML
    private void clickResetInvoiceBtn(ActionEvent event) {
        resetForm();
    }

    @FXML
    private void clickPrintInvoiceBtn(ActionEvent event) {
         try{
            Connection conn = DBConnection.getInstance().getConnection();
            InputStream inputStream = getClass().getResourceAsStream("/reports/invoices.jrxml");
            
            JasperReport jr = JasperCompileManager.compileReport(inputStream);
            
            JasperPrint jp = JasperFillManager.fillReport(jr , null, conn); // (JasperReport, Params, DBConnection)
            
            JasperViewer.viewReport(jp, false);
        }catch(Exception e){
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
    }

    @FXML
    private void clickTableInvoice(MouseEvent event) {
        InvoiceRow selected = tableInvoice.getSelectionModel().getSelectedItem();
        if (selected != null) {
            fillForm(selected);
        }
    }

    // ================= Database helpers =================

    private Connection connection() throws SQLException {
        // Shared connection from your DB connection class: do not close it here.
        return DBConnection.getInstance().getConnection();
    }

    private void loadInvoices() {
        invoices.clear();
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                invoices.add(mapRow(rs));
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private InvoiceRow findById(String id) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ONE)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Reads by column position, so only the SELECT order matters, not the column names. */
    private InvoiceRow mapRow(ResultSet rs) throws SQLException {
        Date date = rs.getDate(6);
        return new InvoiceRow(
                rs.getString(1),                    // invoice id
                rs.getString(2),                    // payment id
                rs.getString(3),                    // status
                rs.getDouble(4),                    // total amount
                rs.getDouble(5),                    // tax
                date == null ? "" : date.toString() // invoice date (yyyy-MM-dd)
        );
    }

    // ================= Form helpers =================

    private void fillForm(InvoiceRow row) {
        invoiceIdTextField.setText(row.getId());
        paymentIdTextField.setText(row.getPaymentId());
        statusTextField.setText(row.getStatus());
        totalAmountTextField.setText(String.format("%.2f", row.getTotalAmount()));
        taxTextField.setText(String.format("%.2f", row.getTax()));
        invoiceDateTextField.setText(row.getInvoiceDate());
    }

    private void resetForm() {
        invoiceIdTextField.clear();
        paymentIdTextField.clear();
        statusTextField.clear();
        totalAmountTextField.clear();
        taxTextField.clear();
        invoiceDateTextField.clear();
        tableInvoice.getSelectionModel().clearSelection();
        invoiceIdTextField.requestFocus();
    }

    private boolean validateForm() {
        if (invoiceIdTextField.getText().trim().isEmpty()
                || paymentIdTextField.getText().trim().isEmpty()
                || statusTextField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Invoice ID, Payment ID and Status are required.");
            return false;
        }
        try {
            double total = Double.parseDouble(totalAmountTextField.getText().trim());
            if (total <= 0) {
                showAlert(Alert.AlertType.WARNING, "Total amount must be greater than zero.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Total amount must be a valid number.");
            return false;
        }
        try {
            double tax = Double.parseDouble(taxTextField.getText().trim());
            if (tax < 0) {
                showAlert(Alert.AlertType.WARNING, "Tax cannot be negative.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Tax must be a valid number (use 0 if there is no tax).");
            return false;
        }
        try {
            LocalDate.parse(invoiceDateTextField.getText().trim());
        } catch (DateTimeParseException e) {
            showAlert(Alert.AlertType.WARNING,
                    "Invoice date must be in the format yyyy-MM-dd (for example 2026-12-25).");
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

    public static class InvoiceRow {
        private final String id, paymentId, status, invoiceDate;
        private final double totalAmount, tax;

        public InvoiceRow(String id, String paymentId, String status,
                          double totalAmount, double tax, String invoiceDate) {
            this.id = id;
            this.paymentId = paymentId;
            this.status = status;
            this.totalAmount = totalAmount;
            this.tax = tax;
            this.invoiceDate = invoiceDate;
        }

        public String getId() { return id; }
        public String getPaymentId() { return paymentId; }
        public String getStatus() { return status; }
        public double getTotalAmount() { return totalAmount; }
        public double getTax() { return tax; }
        public String getInvoiceDate() { return invoiceDate; }
    }
}