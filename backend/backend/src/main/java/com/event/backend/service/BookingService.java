
package com.event.backend.service;

import com.event.backend.model.Booking;
import com.event.backend.model.Event;
import com.event.backend.repository.BookingRepository;
import com.event.backend.repository.EventRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;

    public BookingService(
            EventRepository eventRepository,
            BookingRepository bookingRepository) {
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public Booking bookTicket(Long eventId, String customerName) {

        if (customerName == null || customerName.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Customer name is required"
            );
        }

        Event event = eventRepository.findByIdForUpdate(eventId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Event not found"
            ));

        if (event.getAvailableSeats() <= 0) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Event is sold out"
            );
        }

        event.setAvailableSeats(event.getAvailableSeats() - 1);
        eventRepository.save(event);

        Booking booking = new Booking(eventId, customerName.trim());

        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking cancelBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Booking not found"
            ));

        Event event = eventRepository
            .findByIdForUpdate(booking.getEventId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Event not found"
            ));

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Booking already cancelled"
            );
        }

        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Only confirmed bookings can be cancelled"
            );
        }

        booking.setStatus("CANCELLED");

        event.setAvailableSeats(event.getAvailableSeats() + 1);
        eventRepository.save(event);

        return bookingRepository.save(booking);
    }
        
}
