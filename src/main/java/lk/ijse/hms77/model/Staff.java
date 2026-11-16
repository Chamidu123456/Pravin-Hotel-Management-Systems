package lk.ijse.hms77.model;

import java.time.LocalDate;

public class Staff {
    private String staffId;
    private String name;
    private String email;
    private int phone;
    private String role;
    private LocalDate hireDate;
    
    public Staff(){
        
    }

    public Staff(String staffId, String name, String email, int phone, String role, LocalDate hireDate) {
        this.staffId = staffId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.hireDate = hireDate;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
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

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    @Override
    public String toString() {
        return "Staff{" + "staffId=" + staffId + ", name=" + name + ", email=" + email + ", phone=" + phone + ", role=" + role + ", hireDate=" + hireDate + '}';
    }
    
    
}
