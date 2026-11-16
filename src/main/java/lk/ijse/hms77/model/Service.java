package lk.ijse.hms77.model;

public class Service {
    private String serviceId;
    private String name;
    private String type;
    private double price;
    private String description;
    
    public Service(){
        
    }

    public Service(String serviceId, String name, String type, double price, String description) {
        this.serviceId = serviceId;
        this.name = name;
        this.type = type;
        this.price = price;
        this.description = description;
    }

    public String getServiceId() {
        return serviceId;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Service{" + "serviceId=" + serviceId + ", name=" + name + ", type=" + type + ", price=" + price + ", description=" + description + '}';
    }
}
