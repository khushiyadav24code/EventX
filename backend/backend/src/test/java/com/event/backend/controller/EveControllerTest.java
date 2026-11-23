
package com.event.backend.controller;

import com.event.backend.model.Event;
import com.event.backend.repository.EventRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventRepository eventRepository;

    // TEST 1: Get all events successfully
    @Test
    void shouldGetAllEvents() throws Exception {

        Event event1 = new Event();
        event1.setName("Tech Fest");
        event1.setCategory("Technology");
        event1.setLocation("Bangalore");
        event1.setTotalSeats(100);
        event1.setAvailableSeats(100);
        event1.setPrice(500);

        Event event2 = new Event();
        event2.setName("Music Fest");
        event2.setCategory("Music");
        event2.setLocation("Mumbai");
        event2.setTotalSeats(200);
        event2.setAvailableSeats(200);
        event2.setPrice(1000);

        when(eventRepository.findAll())
                .thenReturn(Arrays.asList(event1, event2));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Tech Fest"))
                .andExpect(jsonPath("$[1].name").value("Music Fest"));
    }

    // TEST 2: Return empty list when no events exist
    @Test
    void shouldReturnEmptyEventList() throws Exception {

        when(eventRepository.findAll())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    // TEST 3: Create event successfully
    @Test
    void shouldCreateEventSuccessfully() throws Exception {

        Event savedEvent = new Event();
        savedEvent.setName("AI Workshop");
        savedEvent.setCategory("Technology");
        savedEvent.setLocation("Bangalore");
        savedEvent.setTotalSeats(50);
        savedEvent.setAvailableSeats(50);
        savedEvent.setPrice(299);

        when(eventRepository.save(any(Event.class)))
                .thenReturn(savedEvent);

        String requestBody = """
                {
                    "name": "AI Workshop",
                    "category": "Technology",
                    "location": "Bangalore",
                    "totalSeats": 50,
                    "availableSeats": 50,
                    "price": 299
                }
                """;

        mockMvc.perform(
                post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("AI Workshop"))
                .andExpect(jsonPath("$.totalSeats").value(50))
                .andExpect(jsonPath("$.price").value(299));
    }

    // TEST 4: Reject invalid JSON request
    @Test
    void shouldRejectInvalidJson() throws Exception {

        mockMvc.perform(
                post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json}")
        )
                .andExpect(status().isBadRequest());
    }
}
