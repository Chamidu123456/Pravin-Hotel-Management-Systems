package lk.ijse.hms77.model;

public class Admin {
    private String adminId;   
    private String name;
    private String email;
    private int phone;
    private String role;   
    
    public Admin(){
    
    }
    
    public Admin(String adminId, String name, String email, int phone, String role){
        this.adminId = adminId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }
    
    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "Admin{" + "adminId=" + adminId + ", name=" + name + ", email=" + email + ", phone=" + phone + ", role=" + role + '}';
    }
}



