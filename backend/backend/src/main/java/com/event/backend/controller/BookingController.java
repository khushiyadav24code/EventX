
package com.event.backend.controller;

import com.event.backend.model.Booking;
import com.event.backend.service.BookingService;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(
            BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/{eventId}")
    public Booking bookTicket(
            @PathVariable Long eventId,
            @RequestBody Map<String, String> request) {

        String customerName =
            request.get("customerName");

        return bookingService.bookTicket(
            eventId,
            customerName
        );
    }

@PutMapping("/{bookingId}/cancel")
public Booking cancelBooking(
        @PathVariable Long bookingId) {

    return bookingService.cancelBooking(bookingId);
}

}
