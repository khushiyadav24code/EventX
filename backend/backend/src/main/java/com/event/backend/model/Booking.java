
package com.event.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long eventId;

    private String customerName;

    private String status;

    private LocalDateTime bookingTime;

    public Booking() {
    }

    public Booking(Long eventId, String customerName) {
        this.eventId = eventId;
        this.customerName = customerName;
        this.status = "CONFIRMED";
        this.bookingTime = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
    this.status = status;
}
    public LocalDateTime getBookingTime() {
        return bookingTime;
    }
}
