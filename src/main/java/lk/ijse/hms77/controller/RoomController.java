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

public class RoomController implements Initializable {

    private static final String HOME_VIEW = "/views/Home.fxml";

    // ===== SQL: edit table/column names here if your script differs =====
    // Column ORDER in the SELECTs must stay: id, number, type, price, status, description
    private static final String SELECT_ALL =
            "SELECT room_id, room_number, room_type, price, status, description "
                    + "FROM room ORDER BY room_id";
    private static final String SELECT_ONE =
            "SELECT room_id, room_number, room_type, price, status, description "
                    + "FROM room WHERE room_id = ?";
    private static final String INSERT =
            "INSERT INTO room (room_id, room_number, room_type, price, status, description) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE room SET room_number = ?, room_type = ?, price = ?, status = ?, "
                    + "description = ? WHERE room_id = ?";
    private static final String DELETE =
            "DELETE FROM room WHERE room_id = ?";

    // ===== Header =====
    @FXML private Button mainMenuBtn;

    // ===== Form fields =====
    @FXML private TextField roomIdTextField;
    @FXML private TextField roomNumberTextField;
    @FXML private TextField roomTypeTextField;
    @FXML private TextField roomPriceTextField;
    @FXML private TextField roomStatusTextField;
    @FXML private TextArea roomDescriptionTextField;

    // ===== Buttons =====
    @FXML private Button roomSaveBtn;
    @FXML private Button roomUpdateBtn;
    @FXML private Button roomDeleteBtn;
    @FXML private Button roomResetBtn;
    @FXML private Button roomPrintBtn;

    // ===== Table =====
    @FXML private TableView<RoomRow> tableRoom;
    @FXML private TableColumn<RoomRow, String> columnId;
    @FXML private TableColumn<RoomRow, String> columnNumber;
    @FXML private TableColumn<RoomRow, String> columnType;
    @FXML private TableColumn<RoomRow, Double> columnPrice;
    @FXML private TableColumn<RoomRow, String> columnStatus;
    @FXML private TableColumn<RoomRow, String> columnDescription;

    private final ObservableList<RoomRow> rooms = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        columnId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnNumber.setCellValueFactory(new PropertyValueFactory<>("number"));
        columnType.setCellValueFactory(new PropertyValueFactory<>("type"));
        columnPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        columnStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        columnDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        tableRoom.setItems(rooms);
        loadRooms();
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

    /** Press ENTER in the Room ID field to load that room from the database. */
    @FXML
    private void pressSearchRoom(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) {
            return;
        }
        String id = roomIdTextField.getText().trim();
        if (id.isEmpty()) {
            return;
        }
        try {
            RoomRow found = findById(id);
            if (found == null) {
                showAlert(Alert.AlertType.INFORMATION, "No room found with ID: " + id);
                return;
            }
            fillForm(found);
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickSaveRoomBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        String id = roomIdTextField.getText().trim();
        try {
            if (findById(id) != null) {
                showAlert(Alert.AlertType.WARNING, "Room ID already exists.");
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(INSERT)) {
                ps.setString(1, id);
                ps.setString(2, roomNumberTextField.getText().trim());
                ps.setString(3, roomTypeTextField.getText().trim());
                ps.setDouble(4, Double.parseDouble(roomPriceTextField.getText().trim()));
                ps.setString(5, roomStatusTextField.getText().trim());
                ps.setString(6, roomDescriptionTextField.getText().trim());
                ps.executeUpdate();
            }
            showAlert(Alert.AlertType.INFORMATION, "Room saved successfully.");
            loadRooms();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            showAlert(Alert.AlertType.WARNING, "This room ID or room number already exists.");
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickUpdateRoomBtn(ActionEvent event) {
        if (!validateForm()) {
            return;
        }
        try (PreparedStatement ps = connection().prepareStatement(UPDATE)) {
            ps.setString(1, roomNumberTextField.getText().trim());
            ps.setString(2, roomTypeTextField.getText().trim());
            ps.setDouble(3, Double.parseDouble(roomPriceTextField.getText().trim()));
            ps.setString(4, roomStatusTextField.getText().trim());
            ps.setString(5, roomDescriptionTextField.getText().trim());
            ps.setString(6, roomIdTextField.getText().trim());

            if (ps.executeUpdate() == 0) {
                showAlert(Alert.AlertType.WARNING, "No room found with this ID to update.");
                return;
            }
            showAlert(Alert.AlertType.INFORMATION, "Room updated successfully.");
            loadRooms();
            resetForm();
        } catch (SQLIntegrityConstraintViolationException e) {
            showAlert(Alert.AlertType.WARNING, "This room number is already used by another room.");
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    @FXML
    private void clickDeleteRoomBtn(ActionEvent event) {
        String id = roomIdTextField.getText().trim();
        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Select a room or enter a room ID to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete room " + id + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(result -> {
            if (result != ButtonType.YES) {
                return;
            }
            try (PreparedStatement ps = connection().prepareStatement(DELETE)) {
                ps.setString(1, id);
                if (ps.executeUpdate() == 0) {
                    showAlert(Alert.AlertType.WARNING, "No room found with this ID.");
                    return;
                }
                showAlert(Alert.AlertType.INFORMATION, "Room deleted successfully.");
                loadRooms();
                resetForm();
            } catch (SQLIntegrityConstraintViolationException e) {
                showAlert(Alert.AlertType.ERROR,
                        "This room cannot be deleted because it has related records "
                                + "(for example reservations).");
            } catch (SQLException e) {
                showDbError(e);
            }
        });
    }

    @FXML
    private void clickResetRoomBtn(ActionEvent event) {
        resetForm();
    }

    @FXML
    private void clickPrintRoomBtn(ActionEvent event) {
         try{
            Connection conn = DBConnection.getInstance().getConnection();
            InputStream inputStream = getClass().getResourceAsStream("/reports/room.jrxml");
            
            JasperReport jr = JasperCompileManager.compileReport(inputStream);
            
            JasperPrint jp = JasperFillManager.fillReport(jr , null, conn); // (JasperReport, Params, DBConnection)
            
            JasperViewer.viewReport(jp, false);
        }catch(Exception e){
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
        
    }

    @FXML
    private void clickTableRoom(MouseEvent event) {
        RoomRow selected = tableRoom.getSelectionModel().getSelectedItem();
        if (selected != null) {
            fillForm(selected);
        }
    }

    // ================= Database helpers =================

    private Connection connection() throws SQLException {
        // Shared connection from your DB connection class: do not close it here.
        return DBConnection.getInstance().getConnection();
    }

    private void loadRooms() {
        rooms.clear();
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rooms.add(mapRow(rs));
            }
        } catch (SQLException e) {
            showDbError(e);
        }
    }

    private RoomRow findById(String id) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(SELECT_ONE)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Reads by column position, so only the SELECT order matters, not the column names. */
    private RoomRow mapRow(ResultSet rs) throws SQLException {
        return new RoomRow(
                rs.getString(1),   // id
                rs.getString(2),   // number
                rs.getString(3),   // type
                rs.getDouble(4),   // price
                rs.getString(5),   // status
                rs.getString(6));  // description
    }

    // ================= Form helpers =================

    private void fillForm(RoomRow row) {
        roomIdTextField.setText(row.getId());
        roomNumberTextField.setText(row.getNumber());
        roomTypeTextField.setText(row.getType());
        roomPriceTextField.setText(String.format("%.2f", row.getPrice()));
        roomStatusTextField.setText(row.getStatus());
        roomDescriptionTextField.setText(row.getDescription());
    }

    private void resetForm() {
        roomIdTextField.clear();
        roomNumberTextField.clear();
        roomTypeTextField.clear();
        roomPriceTextField.clear();
        roomStatusTextField.clear();
        roomDescriptionTextField.clear();
        tableRoom.getSelectionModel().clearSelection();
        roomIdTextField.requestFocus();
    }

    private boolean validateForm() {
        if (roomIdTextField.getText().trim().isEmpty()
                || roomNumberTextField.getText().trim().isEmpty()
                || roomTypeTextField.getText().trim().isEmpty()
                || roomStatusTextField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Room ID, Number, Type and Status are required.");
            return false;
        }
        try {
            double price = Double.parseDouble(roomPriceTextField.getText().trim());
            if (price < 0) {
                showAlert(Alert.AlertType.WARNING, "Room price cannot be negative.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Room price must be a valid number.");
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

    public static class RoomRow {
        private final String id, number, type, status, description;
        private final double price;

        public RoomRow(String id, String number, String type, double price,
                       String status, String description) {
            this.id = id;
            this.number = number;
            this.type = type;
            this.price = price;
            this.status = status;
            this.description = description;
        }

        public String getId() { return id; }
        public String getNumber() { return number; }
        public String getType() { return type; }
        public double getPrice() { return price; }
        public String getStatus() { return status; }
        public String getDescription() { return description; }
    }
}