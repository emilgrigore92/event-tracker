package com.example.eventtracker.controller;

import com.example.eventtracker.dto.EventStatusRequestDto;
import com.example.eventtracker.facade.EventTrackerFacade;
import com.example.eventtracker.util.Status;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
public class EventControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    EventTrackerFacade eventFacade;

    @Test
    @DisplayName("POST /events/status returns 200 and echoes saved DTO")
    public void updateStatus_ok() throws Exception {
        var request = new EventStatusRequestDto("E1", Status.LIVE);
        Mockito.when(eventFacade.save(any(EventStatusRequestDto.class)))
                .thenReturn(request);

        mvc.perform(post("/events/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.eventId").value("E1"))
                .andExpect(jsonPath("$.status").value("LIVE"));
    }

    @Test
    @DisplayName("POST /events/status with blank eventId -> 400 Bad Request")
    void updateStatus_validationError_blankEventId() throws Exception {
        var invalid = """
            {"eventId":"   ","status":"LIVE"}
            """;

        mvc.perform(post("/events/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /events/status with null status -> 400 Bad Request")
    void updateStatus_validationError_nullStatus() throws Exception {
        var invalid = """
      {"eventId":"E1","status":null}
    """;

        mvc.perform(post("/events/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /events/status with invalid enum -> 400 Bad Request")
    void updateStatus_invalidEnum() throws Exception {
        var invalid = """
      {"eventId":"E1","status":"RUNNING"}
    """;

        mvc.perform(post("/events/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /events/status with malformed JSON -> 400 Bad Request")
    void updateStatus_malformedJson() throws Exception {
        var malformed = """
      {"eventId":"E1","status":"LIVE"
    """;

        mvc.perform(post("/events/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformed))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /events/status with empty body -> 400 Bad Request")
    void updateStatus_emptyBody() throws Exception {
        mvc.perform(post("/events/status")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /events/status when facade throws -> 500 Internal Server Error")
    void updateStatus_facadeThrows_500() throws Exception {
        var req = new EventStatusRequestDto("E1", Status.LIVE);
        Mockito.when(eventFacade.save(any(EventStatusRequestDto.class)))
                .thenThrow(new RuntimeException("boom"));

        mvc.perform(post("/events/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError());
    }

}