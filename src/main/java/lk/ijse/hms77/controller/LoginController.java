package lk.ijse.hms77.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField userName;

    @FXML
    private PasswordField password;

    @FXML
    private Button loginBtn;

    @FXML
    public void initialize() {
        
    }

    @FXML
    void btnLoginOnAction(ActionEvent event) {
        String user = userName.getText().trim();
        String pass = password.getText().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Username and Password cannot be empty!");
            return;
        }

        if (user.equals("admin") && pass.equals("1234")) {
            
            try {
               
                Parent root = FXMLLoader.load(getClass().getResource("/views/Home.fxml"));
                
                Stage stage = (Stage) loginBtn.getScene().getWindow();
                
                stage.setScene(new Scene(root));
                stage.setTitle("Pravin Hotel Management System - Home");
                stage.centerOnScreen();
                
            } catch (IOException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Loading Error", "Could not load the home page view. Please check the FXML path.");
            }

        } else {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password. Please try again.");
            password.clear();
            password.requestFocus();
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}