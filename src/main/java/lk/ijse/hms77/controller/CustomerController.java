package lk.ijse.hms77.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class CustomerController {
    @FXML
    private Button customerPrintBtn;

    @FXML
    private Button customerResetBtn;

    @FXML
    private Button customerSaveBtn;

    @FXML
    private Button customerUpdateBtn;

    @FXML
    private TableView<?> tableCustomer;
       
    @FXML
    private Button customerDeleteBtn;
    
    @FXML
    private TextField customerEmailTextField;

    @FXML
    private TextField customerIdTextField;

    @FXML
    private TextField customerNameTextField;

    @FXML
    private TextField customerNicNumberTextField1;

    @FXML
    private TextField customerNicTypeField;

    @FXML
    private TextField customerPhoneTextField;
    
    @FXML
    private TextArea customerAddressTextArea;
    
    @FXML
    private TableColumn<?, ?> customerAddressCol;
    
    @FXML
    private TableColumn<?, ?> customerEmailCol;
    
    @FXML
    private TableColumn<?, ?> customerIDCol;
      
    @FXML
    private TableColumn<?, ?> customerNameCol;
    
    @FXML
    private TableColumn<?, ?> customerNicNumberCol;
    
    @FXML
    private TableColumn<?, ?> customerNicTypeCol;
    
    @FXML
    private TableColumn<?, ?> customerPhoneCol;

    
    
    
    
      
      

}
