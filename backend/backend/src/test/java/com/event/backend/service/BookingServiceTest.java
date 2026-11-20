
package com.event.backend.service;

import com.event.backend.model.Booking;
import com.event.backend.model.Event;
import com.event.backend.repository.BookingRepository;
import com.event.backend.repository.EventRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingService bookingService;

    private Event event;

    @BeforeEach
    void setUp() {
        event = new Event();
        event.setTotalSeats(10);
        event.setAvailableSeats(10);
    }

    // TEST 1: Successful booking
    @Test
    void bookingShouldReduceAvailableSeats() {

        when(eventRepository.findByIdForUpdate(1L))
            .thenReturn(Optional.of(event));

        when(bookingRepository.save(any(Booking.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Booking booking = bookingService.bookTicket(1L, "Rahul");

        assertEquals(9, event.getAvailableSeats());
        assertEquals("Rahul", booking.getCustomerName());
        assertEquals("CONFIRMED", booking.getStatus());

        verify(eventRepository).save(event);
        verify(bookingRepository).save(any(Booking.class));
    }

    // TEST 2: Sold-out event
    @Test
    void bookingShouldFailWhenSoldOut() {

        event.setAvailableSeats(0);

        when(eventRepository.findByIdForUpdate(1L))
            .thenReturn(Optional.of(event));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> bookingService.bookTicket(1L, "Rahul")
        );

        assertEquals(409, exception.getStatusCode().value());

        verify(bookingRepository, never())
            .save(any(Booking.class));
    }

    // TEST 3: Invalid event ID
    @Test
    void bookingShouldFailForInvalidEvent() {

        when(eventRepository.findByIdForUpdate(99L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> bookingService.bookTicket(99L, "Rahul")
        );

        assertEquals(404, exception.getStatusCode().value());
    }

    // TEST 4: Empty customer name
    @Test
    void bookingShouldFailForEmptyCustomerName() {

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> bookingService.bookTicket(1L, "")
        );

        assertEquals(400, exception.getStatusCode().value());

        verifyNoInteractions(
            eventRepository,
            bookingRepository
        );
    }

    // TEST 5: Successful cancellation
    @Test
    void cancellationShouldRestoreAvailableSeat() {

        Booking booking = new Booking(1L, "Rahul");

        when(bookingRepository.findById(1L))
            .thenReturn(Optional.of(booking));

        when(eventRepository.findByIdForUpdate(1L))
            .thenReturn(Optional.of(event));

        when(bookingRepository.save(any(Booking.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.cancelBooking(1L);

        assertEquals("CANCELLED", result.getStatus());
        assertEquals(11, event.getAvailableSeats());

        verify(eventRepository).save(event);
        verify(bookingRepository).save(booking);
    }

    // TEST 6: Duplicate cancellation
    @Test
    void cancellationShouldFailWhenAlreadyCancelled() {

        Booking booking = new Booking(1L, "Rahul");
        booking.setStatus("CANCELLED");

        when(bookingRepository.findById(1L))
            .thenReturn(Optional.of(booking));

        when(eventRepository.findByIdForUpdate(1L))
            .thenReturn(Optional.of(event));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> bookingService.cancelBooking(1L)
        );

        assertEquals(409, exception.getStatusCode().value());
        assertEquals(10, event.getAvailableSeats());

        verify(eventRepository, never())
            .save(any(Event.class));

        verify(bookingRepository, never())
            .save(any(Booking.class));
    }

    // TEST 7: Invalid booking ID
    @Test
    void cancellationShouldFailForInvalidBooking() {

        when(bookingRepository.findById(99L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> bookingService.cancelBooking(99L)
        );

        assertEquals(404, exception.getStatusCode().value());

        verifyNoInteractions(eventRepository);
    }
}
