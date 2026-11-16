
package lk.ijse.hms77.model;

import java.time.LocalDate;

public class Invoices {
    private String invoiceId;
    private String paymentId;
    private String status;
    private double totalAmount;
    private double tax;
    private LocalDate invoiceDate;
    
    public Invoices(){
        
    }

    public Invoices(String invoiceId, String paymentId, String status, double totalAmount, double tax, LocalDate invoiceDate) {
        this.invoiceId = invoiceId;
        this.paymentId = paymentId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.tax = tax;
        this.invoiceDate = invoiceDate;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getTax() {
        return tax;
    }

    public void setTax(double tax) {
        this.tax = tax;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    @Override
    public String toString() {
        return "Invoices{" + "invoiceId=" + invoiceId + ", paymentId=" + paymentId + ", status=" + status + ", totalAmount=" + totalAmount + ", tax=" + tax + ", invoiceDate=" + invoiceDate + '}';
    }  
}
