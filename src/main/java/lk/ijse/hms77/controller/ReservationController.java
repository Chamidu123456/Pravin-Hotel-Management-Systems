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

public class ReservationController implements Initializable {

    private static final String HOME_VIEW = "/views/Home.fxml";

    // MySQL error codes for foreign key problems
    private static final int ERR_FK_PARENT_FAILS = 1451;  // row is referenced elsewhere
    private static final int ERR_FK_CHILD_FAILS = 1452;   // customer/room does not exist

    // ===== SQL: edit table/column names here if your script differs =====
    // Column ORDER in the SELECTs must stay:
    // reservation id, customer id, room id, id type, email,
    // reservation date, check-in date, check-out date
    private static final String SELECT_ALL =
            "SELECT reservation_id, customer_id, room_id, id_type, email, "
                    + "reservation_date, check_in_date, check_out_date "
                    + "FROM reservation ORDER BY reservation_id";
    private static final String SELECT_ONE =
            "SELECT reservation_id, customer_id, room_id, id_type, email, "
                    + "reservation_date, check_in_date, check_out_date "
                    + "FROM reservation WHERE reservation_id = ?";
    private static final String INSERT =
            "INSERT INTO reservation (reservation_id, customer_id, room_id, id_type, email, "
                    + "reservation_date, check_in_date, check_out_date) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE reservation SET customer_id = ?, room_id = ?, id_type = ?, email = ?, "
                    + "reservation_date = ?, check_in_date = ?, check_out_date = ? "
                    + "WHERE reservation_id = ?";
    private static final String DELETE =
            "DELETE FROM reservation WHERE reservation_id = ?";

    // ===== Header =====
    @FXML private Button mainMenuBtn;

    // ===== Form fields =====
    @FXML private TextField reservationIdTextField;
    @FXML private TextField customerIDTextField;
    @FXML private TextField roomIdTextField;
    @FXML private TextField IdTypeTextField;
    @FXML private TextField reservationEmailTextField;
    @FXML private TextField reservationDateTextField;
    @FXML private TextField reservationCheckInDateTextField;
    @FXML private TextField reservationCheckOutDateTextField;

    // ===== Buttons =====
    @FXML private Button reservationSaveBtn;
    @FXML private Button reservationUpdateBtn;
    @FXML private Button reservationDeleteBtn;
    @FXML private Button reservationResetBtn;
    @FXML private Button reservationPrintBtn;

    // ===== Table =====
    @FXML private TableView<ReservationRow> tableReservation;
    @FXML private TableColumn<ReservationRow, String> columnReservationId;
    @FXML private TableColumn<ReservationRow, String> columnCustomerID;
    @FXML private TableColumn<ReservationRow, String> columnRoomId;
    @FXML private TableColumn<ReservationRow, String> columnIdType;
    @FXML private TableColumn<ReservationRow, String> columnEmail;
    @FXML private TableColumn<ReservationRow, String> columnReservationDate;
    @FXML private TableColumn<ReservationRow, String> columnCheckInDate;
    @FXML private TableColumn<ReservationRow, String> columnCheckOutDate;

    private final ObservableList<ReservationRow> reservations = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        columnReservationId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnCustomerID.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        columnRoomId.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        columnIdType.setCellValueFactory(new PropertyValueFactory<>("idType"));
        columnEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        columnReservationDate.setCellValueFactory(new PropertyValueFactory<>("reservationDate"));
        columnCheckInDate.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        columnCheckOutDate.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));

        tableReservation.setItems(reservations);
        loadReservations();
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

    /** Press ENTER in the Reservation ID field to load that reservation from the database. */
    @FXML
    private void pressSearchReservation(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) {
            return;
        }
        String id = reservationIdTextField.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try {
            ReservationRow found = findById(id);
            if (found == null) {
                showAlert(Alert.AlertType.INFORMATION, "No reservation found with ID: " + id);
                return;
            }
            fillForm(found);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickSaveReservationBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        String id = reservationIdTextField.getText().trim();
        try {
            if (findById(id) != null) {
                showAlert(Alert.AlertType.WARNING, "Reservation ID already exists.");
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(INSERT)) {
                ps.setString(1, id);
                ps.setString(2, customerIDTextField.getText().trim());
                ps.setString(3, roomIdTextField.getText().trim());
                ps.setString(4, IdTypeTextField.getText().trim());
                ps.setString(5, reservationEmailTextField.getText().trim());
                ps.setDate(6, toSqlDate(reservationDateTextField));
                ps.setDate(7, toSqlDate(reservationCheckInDateTextField));
                ps.setDate(8, toSqlDate(reservationCheckOutDateTextField));
                ps.executeUpdate();
            }
            showAlert(Alert.AlertType.INFORMATION, "Reservation saved successfully.");
            loadReservations();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == ERR_FK_CHILD_FAILS) {
                showAlert(Alert.AlertType.WARNING,
                        "Customer ID or Room ID does not exist. Add them first on their pages.");
            } else {
                showAlert(Alert.AlertType.WARNING, "This reservation ID already exists.");
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickUpdateReservationBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        try (PreparedStatement ps = connection().prepareStatement(UPDATE)) {
            ps.setString(1, customerIDTextField.getText().trim());
            ps.setString(2, roomIdTextField.getText().trim());
            ps.setString(3, IdTypeTextField.getText().trim());
            ps.setString(4, reservationEmailTextField.getText().trim());
            ps.setDate(5, toSqlDate(reservationDateTextField));
            ps.setDate(6, toSqlDate(reservationCheckInDateTextField));
            ps.setDate(7, toSqlDate(reservationCheckOutDateTextField));
            ps.setString(8, reservationIdTextField.getText().trim());

            if (ps.executeUpdate() == 0) {
                showAlert(Alert.AlertType.WARNING, "No reservation found with this ID to update.");
                return;
            }
            showAlert(Alert.AlertType.INFORMATION, "Reservation updated successfully.");
            loadReservations();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == ERR_FK_CHILD_FAILS) {
                showAlert(Alert.AlertType.WARNING,
                        "Customer ID or Room ID does not exist. Add them first on their pages.");
            } else {
                showDbError(e);
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickDeleteReservationBtn(ActionEvent event) {
        String id = reservationIdTextField.getText().trim();
        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Select a reservation or enter a reservation ID to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete reservation " + id + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(result -> {
            if (result != ButtonType.YES) {
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(DELETE)) {
                ps.setString(1, id);
                if (ps.executeUpdate() == 0) {
                    showAlert(Alert.AlertType.WARNING, "No reservation found with this ID.");
                    return;
                }
                showAlert(Alert.AlertType.INFORMATION, "Reservation deleted successfully.");
                loadReservations();
                resetForm();
            } catch (SQLIntegrityConstraintViolationException e) {
                showAlert(Alert.AlertType.ERROR,
                        "This reservation cannot be deleted because it has related records "
                                + "(for example payments or invoices).");
            } catch (SQLException e) {
                showDbError(e);
            }
        });
    }

    @FXML
    private void clickResetReservationBtn(ActionEvent event) {
        resetForm();
    }

    @FXML
    private void clickPrintReservationBtn(ActionEvent event) {
         try{
            Connection conn = DBConnection.getInstance().getConnection();
            InputStream inputStream = getClass().getResourceAsStream("/reports/reservation.jrxml");
            
            JasperReport jr = JasperCompileManager.compileReport(inputStream);
            
            JasperPrint jp = JasperFillManager.fillReport(jr , null, conn); // (JasperReport, Params, DBConnection)
            
            JasperViewer.viewReport(jp, false);
        }catch(Exception e){
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }

    }

    @FXML
    private void clickTableReservation(MouseEvent event) {
        ReservationRow selected = tableReservation.getSelectionModel().getSelectedItem();
        if (selected != null) {
            fillForm(selected);
        }
    }

    // ================= Database helpers =================

    private Connection connection() throws SQLException {
        // Shared connection from your DB connection class: do not close it here.
        return DBConnection.getInstance().getConnection();
    }

    private void loadReservations() {
        reservations.clear();
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reservations.add(mapRow(rs));
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private ReservationRow findById(String id) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ONE)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Reads by column position, so only the SELECT order matters, not the column names. */
    private ReservationRow mapRow(ResultSet rs) throws SQLException {
        return new ReservationRow(
                rs.getString(1),        // reservation id
                rs.getString(2),        // customer id
                rs.getString(3),        // room id
                rs.getString(4),        // id type
                rs.getString(5),        // email
                dateText(rs, 6),        // reservation date
                dateText(rs, 7),        // check-in date
                dateText(rs, 8));       // check-out date
    }

    /** Returns the date as yyyy-MM-dd (works for DATE and DATETIME columns), or "" if NULL. */
    private String dateText(ResultSet rs, int index) throws SQLException {
        Date date = rs.getDate(index);
        return date == null ? "" : date.toString();
    }

    private Date toSqlDate(TextField field) {
        return Date.valueOf(LocalDate.parse(field.getText().trim()));
    }

    // ================= Form helpers =================

    private void fillForm(ReservationRow row) {
        reservationIdTextField.setText(row.getId());
        customerIDTextField.setText(row.getCustomerId());
        roomIdTextField.setText(row.getRoomId());
        IdTypeTextField.setText(row.getIdType());
        reservationEmailTextField.setText(row.getEmail());
        reservationDateTextField.setText(row.getReservationDate());
        reservationCheckInDateTextField.setText(row.getCheckInDate());
        reservationCheckOutDateTextField.setText(row.getCheckOutDate());
    }

    private void resetForm() {
        reservationIdTextField.clear();
        customerIDTextField.clear();
        roomIdTextField.clear();
        IdTypeTextField.clear();
        reservationEmailTextField.clear();
        reservationDateTextField.clear();
        reservationCheckInDateTextField.clear();
        reservationCheckOutDateTextField.clear();
        tableReservation.getSelectionModel().clearSelection();
        reservationIdTextField.requestFocus();
    }

    private boolean validateForm() {
        String email = reservationEmailTextField.getText().trim();

        if (reservationIdTextField.getText().trim().isEmpty()
                || customerIDTextField.getText().trim().isEmpty()
                || roomIdTextField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Reservation ID, Customer ID and Room ID are required.");
            return false;
        }
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            showAlert(Alert.AlertType.WARNING, "Invalid email address.");
            return false;
        }
        try {
            LocalDate.parse(reservationDateTextField.getText().trim());
            LocalDate checkIn = LocalDate.parse(reservationCheckInDateTextField.getText().trim());
            LocalDate checkOut = LocalDate.parse(reservationCheckOutDateTextField.getText().trim());

            if (!checkOut.isAfter(checkIn)) {
                showAlert(Alert.AlertType.WARNING, "Check-out date must be after the check-in date.");
                return false;
            }
        } catch (DateTimeParseException e) {
            showAlert(Alert.AlertType.WARNING,
                    "Dates must be in the format yyyy-MM-dd (for example 2026-12-25).");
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

    public static class ReservationRow {
        private final String id, customerId, roomId, idType, email,
                reservationDate, checkInDate, checkOutDate;

        public ReservationRow(String id, String customerId, String roomId, String idType,
                              String email, String reservationDate,
                              String checkInDate, String checkOutDate) {
            this.id = id;
            this.customerId = customerId;
            this.roomId = roomId;
            this.idType = idType;
            this.email = email;
            this.reservationDate = reservationDate;
            this.checkInDate = checkInDate;
            this.checkOutDate = checkOutDate;
        }

        public String getId() { return id; }
        public String getCustomerId() { return customerId; }
        public String getRoomId() { return roomId; }
        public String getIdType() { return idType; }
        public String getEmail() { return email; }
        public String getReservationDate() { return reservationDate; }
        public String getCheckInDate() { return checkInDate; }
        public String getCheckOutDate() { return checkOutDate; }
    }
}