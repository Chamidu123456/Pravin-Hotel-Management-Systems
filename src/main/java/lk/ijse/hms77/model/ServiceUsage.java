package lk.ijse.hms77.model;

public class ServiceUsage {
    private String serviceUsage;
    private String serviceId;
    private String customerId;
    private int quantity;
    private double totalAmount;
    
    public ServiceUsage(){
        
    }

    public ServiceUsage(String serviceUsage, String serviceId, String customerId, int quantity, double totalAmount) {
        this.serviceUsage = serviceUsage;
        this.serviceId = serviceId;
        this.customerId = customerId;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
    }

    public String getServiceUsage() {
        return serviceUsage;
    }

    public void setServiceUsage(String serviceUsage) {
        this.serviceUsage = serviceUsage;
    }

    public String getServiceId() {
        return serviceId;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Override
    public String toString() {
        return "ServiceUsage{" + "serviceUsage=" + serviceUsage + ", serviceId=" + serviceId + ", customerId=" + customerId + ", quantity=" + quantity + ", totalAmount=" + totalAmount + '}';
    }  
}
