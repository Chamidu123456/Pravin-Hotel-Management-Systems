package lk.ijse.hms77.model;

import java.time.LocalDate;

public class Reservation {
    private String reservationId;
    private String customerId;
    private String roomId;
    private String idType;
    private String email;
    private LocalDate reservationDate;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    
    public Reservation(){
        
    }

    public Reservation(String reservationId, String customerId, String roomId, String idType, String email, LocalDate reservationDate, LocalDate checkInDate, LocalDate checkOutDate) {
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.roomId = roomId;
        this.idType = idType;
        this.email = email;
        this.reservationDate = reservationDate;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
    }
    
    

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    @Override
    public String toString() {
        return "Reservation{" + "reservationId=" + reservationId + ", customerId=" + customerId + ", roomId=" + roomId + ", idType=" + idType + ", email=" + email + ", reservationDate=" + reservationDate + ", checkInDate=" + checkInDate + ", checkOutDate=" + checkOutDate + '}';
    }
}
