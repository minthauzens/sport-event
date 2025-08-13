package lv.home.sport.sportevent.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import lv.home.sport.sportevent.model.dto.ChangeStatusRequest;
import lv.home.sport.sportevent.model.dto.CreateOrUpdateSportEventRequest;
import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;
import lv.home.sport.sportevent.service.SportEventService;

@WebMvcTest(SportEventController.class)
class SportEventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SportEventService service;

    private SportEvent testEvent;
    private CreateOrUpdateSportEventRequest createRequest;

    @BeforeEach
    void setUp() {
        testEvent = new SportEvent();
        testEvent.setId(1L);
        testEvent.setName("Test Event");
        testEvent.setSport("Football");
        testEvent.setStatus(SportEventStatus.INACTIVE);
        testEvent.setStartTime(LocalDateTime.now().plusDays(1));

        createRequest = new CreateOrUpdateSportEventRequest(
            "New Event",
            "Basketball",
            SportEventStatus.INACTIVE,
            LocalDateTime.now().plusHours(2)
        );
    }

    @Test
    void getAllSportEvents_ShouldReturnEventsList() throws Exception {
        
        when(service.getAllSportEvents(any(), any())).thenReturn(Arrays.asList(testEvent));


        mockMvc.perform(get("/sport-event/"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(service).getAllSportEvents(null, null);
    }

    @Test
    void getSportEventById_WithValidId_ShouldReturnEvent() throws Exception {
        when(service.getSportEvent(1L)).thenReturn(Optional.of(testEvent));

        mockMvc.perform(get("/sport-event/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(service).getSportEvent(1L);
    }

    @Test
    void getSportEventById_WithInvalidId_ShouldReturn404() throws Exception {
        
        when(service.getSportEvent(999L)).thenReturn(Optional.empty());


        mockMvc.perform(get("/sport-event/{id}", 999L))
                .andExpect(status().isNotFound());

        verify(service).getSportEvent(999L);
    }

    @Test
    void createSportEvent_ShouldReturnCreatedEvent() throws Exception {
        
        when(service.saveSportEvent(any())).thenReturn(testEvent);
        String requestJson = objectMapper.writeValueAsString(createRequest);


        mockMvc.perform(post("/sport-event/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(service).saveSportEvent(any(CreateOrUpdateSportEventRequest.class));
    }

    @Test
    void updateSportEvent_ShouldReturnUpdatedEvent() throws Exception {
        
        when(service.updateSportEvent(any(), eq(1L))).thenReturn(testEvent);
        String requestJson = objectMapper.writeValueAsString(createRequest);


        mockMvc.perform(put("/sport-event/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(service).updateSportEvent(any(CreateOrUpdateSportEventRequest.class), eq(1L));
    }

    @Test
    void changeStatus_ShouldReturnUpdatedEvent() throws Exception {
        
        ChangeStatusRequest statusRequest = new ChangeStatusRequest(SportEventStatus.ACTIVE);
        when(service.changeStatus(1L, SportEventStatus.ACTIVE)).thenReturn(testEvent);
        String requestJson = objectMapper.writeValueAsString(statusRequest);


        mockMvc.perform(put("/sport-event/{id}/status", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(service).changeStatus(1L, SportEventStatus.ACTIVE);
    }

    @Test
    void deleteSportEvent_ShouldReturnNoContent() throws Exception {
        
        doNothing().when(service).deleteSportEvent(1L);


        mockMvc.perform(delete("/sport-event/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(service).deleteSportEvent(1L);
    }
}