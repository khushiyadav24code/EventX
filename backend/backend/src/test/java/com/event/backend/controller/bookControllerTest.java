
package com.event.backend.controller;

import com.event.backend.model.Booking;
import com.event.backend.service.BookingService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    // TEST 1: Book ticket successfully
    @Test
    void shouldBookTicketSuccessfully() throws Exception {

        Booking booking = new Booking(1L, "Rahul");

        when(bookingService.bookTicket(1L, "Rahul"))
                .thenReturn(booking);

        mockMvc.perform(
                post("/api/bookings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Rahul\"}")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value(1))
                .andExpect(jsonPath("$.customerName").value("Rahul"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    // TEST 2: Cancel booking successfully
    @Test
    void shouldCancelBookingSuccessfully() throws Exception {

        Booking booking = new Booking(1L, "Rahul");
        booking.setStatus("CANCELLED");

        when(bookingService.cancelBooking(1L))
                .thenReturn(booking);

        mockMvc.perform(
                put("/api/bookings/1/cancel")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.customerName").value("Rahul"));
    }

    // TEST 3: Reject duplicate cancellation
    @Test
    void shouldRejectDuplicateCancellation() throws Exception {

        when(bookingService.cancelBooking(1L))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Booking already cancelled"
                ));

        mockMvc.perform(
                put("/api/bookings/1/cancel")
        )
                .andExpect(status().isConflict());
    }

    // TEST 4: Return 404 for invalid booking
    @Test
    void shouldReturnNotFoundForInvalidBooking() throws Exception {

        when(bookingService.cancelBooking(99L))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"
                ));

        mockMvc.perform(
                put("/api/bookings/99/cancel")
        )
                .andExpect(status().isNotFound());
    }
}
