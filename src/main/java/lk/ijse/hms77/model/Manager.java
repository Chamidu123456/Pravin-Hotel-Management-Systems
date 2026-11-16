package lk.ijse.hms77.model;

public class Manager {
    private String managerId;
    private String name;
    private String email;
    private int phone;
    
    public Manager(){
        
    }

    public Manager(String managerId, String name, String email, int phone) {
        this.managerId = managerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
    
    public String getManagerId() {
        return managerId;
    }

    public void setManagerId(String managerId) {
        this.managerId = managerId;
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
    
    @Override
    public String toString() {
        return "Manager{" + "managerId=" + managerId + ", name=" + name + ", email=" + email + ", phone=" + phone + '}';
    }
    
    
}
