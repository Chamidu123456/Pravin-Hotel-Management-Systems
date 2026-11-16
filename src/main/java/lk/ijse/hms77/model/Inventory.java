package lk.ijse.hms77.model;

public class Inventory {
    private String inventoryId;
    private String staffId;
    private String itemName;
    private String status;
    private int quantity;
    
    
    public Inventory(){
        
    }
    
    public Inventory(String inventoryId, String staffId, String itemName, String status, int quantity){
        this.inventoryId = inventoryId;
        this.staffId = staffId;
        this.itemName = itemName;
        this.status = status;
        this.quantity = quantity;
    
    }

    public String getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(String inventoryId) {
        this.inventoryId = inventoryId;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "Inventory{" + "inventoryId=" + inventoryId + ", staffId=" + staffId + ", itemName=" + itemName + ", status=" + status + ", quantity=" + quantity + '}';
    }
    
    
    
}
