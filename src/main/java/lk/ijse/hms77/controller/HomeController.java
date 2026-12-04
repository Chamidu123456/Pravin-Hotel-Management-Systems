
package lk.ijse.hms77.controller;

import java.io.IOException;
import java.net.URL;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

public class HomeController {
    @FXML
    private Button customerNavBtn;

    @FXML
    private Button homeNavBtn;

    @FXML
    private Button inventoryNavBtn;

    @FXML
    private Button invoiceNavBtn;

    @FXML
    private Button logoutBtn;

    @FXML
    private Button paymentNavBtn;

    @FXML
    private Button reservationNavBtn;

    @FXML
    private Button roomNavBtn;

    @FXML
    private Button serviceNavBtn;

    @FXML
    private Button serviceUsageNavBtn;

    @FXML
    private Button staffNavBtn;
    
    @FXML
    private void initialize() {
        
    }

   

    @FXML
    void navigateToCustomers(ActionEvent event) {
        navigateTo(event, "/views/Customer.fxml", "Customers");
    }

    @FXML
    void navigateToDashboard(ActionEvent event) {
       

    }

    @FXML
    void navigateToInventory(ActionEvent event) {
        navigateTo(event, "/views/Inventory.fxml", "Inventory");
    }

    @FXML
    void navigateToInvoices(ActionEvent event) {
        navigateTo(event, "/views/Invoice.fxml", "Invoices");


    }

    @FXML
    void navigateToPayments(ActionEvent event) {
        navigateTo(event, "/views/Payment.fxml", "Payment");


    }

    @FXML
    void navigateToReservations(ActionEvent event) {
        navigateTo(event, "/views/Reservation.fxml", "Reservation");


    }

    @FXML
    void navigateToRooms(ActionEvent event) {
        navigateTo(event, "/views/Room.fxml", "Rooms");

    }

    @FXML
    void navigateToServiceUsage(ActionEvent event) {
        navigateTo(event, "/views/ServiceUsage.fxml", "ServiceUsage");


    }

    @FXML
    void navigateToServices(ActionEvent event) {
        navigateTo(event, "/views/Service.fxml", "Services");


    }

    @FXML
    void navigateToStaff(ActionEvent event) {
        navigateTo(event, "/views/Staff.fxml", "Staff");


    }
    
    @FXML
    void logout(ActionEvent event) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to logout?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.YES) {
                navigateTo(event, "/views/Login.fxml", "Login");
            }
        });

    }
    
    private void navigateTo(ActionEvent event, String fxmlPath, String pageName) {
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                showError(pageName + " page is not created yet (" + fxmlPath + " not found).");
                return;
            }
            Parent root = FXMLLoader.load(resource);
            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Pravin Hotel Management System - " + pageName);
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to load " + pageName + " page: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.show();
    }
    
        
    
}
