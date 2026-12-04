package lk.ijse.hms77.model;

public class Customer {
    private String customerId;
    private String name;
    private String email;
    private int phone;
    private String address;
    private String nic_number;
    private String nic_type;
    
    public Customer(){
        
    }

    public Customer(String customerId, String name, String email, int phone, String address, String nic_number, String nic_type) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.nic_number = nic_number;
        this.nic_type = nic_type;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getPhone() {
        return phone;
    }

    public void setPhone(int phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getNic_number() {
        return nic_number;
    }

    public void setNic_number(String nic_number) {
        this.nic_number = nic_number;
    }

    public String getNic_type() {
        return nic_type;
    }

    public void setNic_type(String nic_type) {
        this.nic_type = nic_type;
    }

    @Override
    public String toString() {
        return "Customer{" + "customerId=" + customerId + ", name=" + name + ", email=" + email + ", phone=" + phone + ", address=" + address + ", nic_number=" + nic_number + ", nic_type=" + nic_type + '}';
    }
    
    
    
    

   
}


