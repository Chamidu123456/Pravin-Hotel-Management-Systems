package lk.ijse.hms77.model;

import java.time.LocalDate;

public class Payment {
    private String paymentId;
    private String reservationId;
    private String staffId;
    private double amount;
    private String status;
    private String method;
    private LocalDate paymentDate;
    
    public Payment(){
        
    }

    public Payment(String paymentId, String reservationId, String staffId, double amount, String status, String method, LocalDate paymentDate) {
        this.paymentId = paymentId;
        this.reservationId = reservationId;
        this.staffId = staffId;
        this.amount = amount;
        this.status = status;
        this.method = method;
        this.paymentDate = paymentDate;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    @Override
    public String toString() {
        return "Payment{" + "paymentId=" + paymentId + ", reservationId=" + reservationId + ", staffId=" + staffId + ", amount=" + amount + ", status=" + status + ", method=" + method + ", paymentDate=" + paymentDate + '}';
    }
}
