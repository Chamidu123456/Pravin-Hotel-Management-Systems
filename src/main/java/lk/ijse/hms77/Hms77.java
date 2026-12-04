package lk.ijse.hms77;

import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;



public class Hms77 extends Application{
     public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        URL fxml = getClass().getResource("/views/Login.fxml");
        if (fxml == null) {
            throw new IllegalStateException(
                "Login.fxml not found. Expected at src/main/resources/views/Login.fxml");
        }

        Parent root = FXMLLoader.load(fxml);

        primaryStage.setScene(new Scene(root));
        primaryStage.setTitle("Pravin Hotel Management System - Login");
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }
    
    
    
    
}