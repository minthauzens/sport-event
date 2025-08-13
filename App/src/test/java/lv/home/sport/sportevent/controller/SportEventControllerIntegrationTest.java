package lv.home.sport.sportevent.controller;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import lv.home.sport.sportevent.model.dto.ChangeStatusRequest;
import lv.home.sport.sportevent.model.dto.CreateOrUpdateSportEventRequest;
import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;
import lv.home.sport.sportevent.repository.SportEventRepository;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
@Transactional
class SportEventControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SportEventRepository repository;

    private SportEvent testEvent;
    private CreateOrUpdateSportEventRequest createRequest;

    @BeforeEach
    void setUp() {
        repository.deleteAll();

        testEvent = new SportEvent();
        testEvent.setName("Test Championship");
        testEvent.setSport("Football");
        testEvent.setStatus(SportEventStatus.INACTIVE);
        testEvent.setStartTime(LocalDateTime.now().plusDays(1));
        testEvent = repository.save(testEvent);

        createRequest = new CreateOrUpdateSportEventRequest(
                "New Event",
                "Basketball",
                SportEventStatus.INACTIVE,
                LocalDateTime.now().plusHours(2));
    }

    @Test
    void getAllSportEvents_ShouldReturnAllEvents() throws Exception {
        mockMvc.perform(get("/sport-events/"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(testEvent.getId().intValue())))
                .andExpect(jsonPath("$[0].name", is(testEvent.getName())))
                .andExpect(jsonPath("$[0].sport", is(testEvent.getSport())))
                .andExpect(jsonPath("$[0].status", is(testEvent.getStatus().toString())));
    }

    @Test
    void getAllSportEvents_WithSportFilter_ShouldReturnFilteredEvents() throws Exception {
        SportEvent basketballEvent = new SportEvent();
        basketballEvent.setName("Basketball Game");
        basketballEvent.setSport("Basketball");
        basketballEvent.setStatus(SportEventStatus.ACTIVE);
        basketballEvent.setStartTime(LocalDateTime.now().plusHours(1));
        repository.save(basketballEvent);

        mockMvc.perform(get("/sport-events/")
                .param("sports", "Football"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].sport", is("Football")));
    }

    @Test
    void getAllSportEvents_WithStatusFilter_ShouldReturnFilteredEvents() throws Exception {
        mockMvc.perform(get("/sport-events/")
                .param("statuses", "INACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status", is("INACTIVE")));
    }

    @Test
    void getSportEventById_WithValidId_ShouldReturnEvent() throws Exception {
        mockMvc.perform(get("/sport-events/{id}", testEvent.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(testEvent.getId().intValue())))
                .andExpect(jsonPath("$.name", is(testEvent.getName())))
                .andExpect(jsonPath("$.sport", is(testEvent.getSport())))
                .andExpect(jsonPath("$.status", is(testEvent.getStatus().toString())));
    }

    @Test
    void getSportEventById_WithInvalidId_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/sport-events/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void createSportEvent_WithValidRequest_ShouldCreateEvent() throws Exception {
        String requestJson = objectMapper.writeValueAsString(createRequest);

        mockMvc.perform(post("/sport-events/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name", is(createRequest.name())))
                .andExpect(jsonPath("$.sport", is(createRequest.sport())))
                .andExpect(jsonPath("$.status", is(createRequest.status().toString())));

        List<SportEvent> events = repository.findAll();
        assertEquals(2, events.size());
    }

    @Test
    void createSportEvent_WithInvalidRequest_ShouldReturn400() throws Exception {
        CreateOrUpdateSportEventRequest invalidRequest = new CreateOrUpdateSportEventRequest(
                "", // Empty name
                "Basketball",
                SportEventStatus.INACTIVE,
                LocalDateTime.now().plusHours(2));

        String requestJson = objectMapper.writeValueAsString(invalidRequest);

        mockMvc.perform(post("/sport-events/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateSportEvent_WithValidRequest_ShouldUpdateEvent() throws Exception {
        CreateOrUpdateSportEventRequest updateRequest = new CreateOrUpdateSportEventRequest(
                "Updated Event",
                "Tennis",
                SportEventStatus.INACTIVE,
                LocalDateTime.now().plusDays(2));

        String requestJson = objectMapper.writeValueAsString(updateRequest);

        mockMvc.perform(put("/sport-events/{id}", testEvent.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is(updateRequest.name())))
                .andExpect(jsonPath("$.sport", is(updateRequest.sport())));

        SportEvent updatedEvent = repository.findById(testEvent.getId()).orElseThrow();
        assertEquals(updateRequest.name(), updatedEvent.getName());
        assertEquals(updateRequest.sport(), updatedEvent.getSport());
    }

    @Test
    void changeStatus_WithValidTransition_ShouldUpdateStatus() throws Exception {
        ChangeStatusRequest statusRequest = new ChangeStatusRequest(SportEventStatus.ACTIVE);
        String requestJson = objectMapper.writeValueAsString(statusRequest);

        mockMvc.perform(put("/sport-events/{id}/status", testEvent.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ACTIVE")));

        SportEvent updatedEvent = repository.findById(testEvent.getId()).orElseThrow();
        assertEquals(SportEventStatus.ACTIVE, updatedEvent.getStatus());
    }

    @Test
    void changeStatus_WithInvalidTransition_ShouldReturn409() throws Exception {
        testEvent.setStatus(SportEventStatus.FINISHED);
        repository.save(testEvent);

        ChangeStatusRequest statusRequest = new ChangeStatusRequest(SportEventStatus.ACTIVE);
        String requestJson = objectMapper.writeValueAsString(statusRequest);

        mockMvc.perform(put("/sport-events/{id}/status", testEvent.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isConflict());
    }

    @Test
    void changeStatus_WithPastStartTime_ShouldReturn409() throws Exception {
        testEvent.setStartTime(LocalDateTime.now().minusHours(1));
        repository.save(testEvent);

        ChangeStatusRequest statusRequest = new ChangeStatusRequest(SportEventStatus.ACTIVE);
        String requestJson = objectMapper.writeValueAsString(statusRequest);

        mockMvc.perform(put("/sport-events/{id}/status", testEvent.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isConflict());
    }

    @Test
    void changeStatus_WithNonExistentEvent_ShouldReturn404() throws Exception {
        ChangeStatusRequest statusRequest = new ChangeStatusRequest(SportEventStatus.ACTIVE);
        String requestJson = objectMapper.writeValueAsString(statusRequest);

        mockMvc.perform(put("/sport-events/{id}/status", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteSportEvent_WithValidId_ShouldDeleteEvent() throws Exception {
        mockMvc.perform(delete("/sport-events/{id}", testEvent.getId()))
                .andExpect(status().isNoContent());

        assertTrue(repository.findById(testEvent.getId()).isEmpty());
    }

    @Test
    void deleteSportEvent_WithInvalidId_ShouldReturn204() throws Exception {
        mockMvc.perform(delete("/sport-events/{id}", 999L))
                .andExpect(status().isNoContent());
    }

    @Test
    void getAllSportEvents_WithMultipleFilters_ShouldReturnFilteredEvents() throws Exception {
        SportEvent activeFootball = new SportEvent();
        activeFootball.setName("Active Football");
        activeFootball.setSport("Football");
        activeFootball.setStatus(SportEventStatus.ACTIVE);
        activeFootball.setStartTime(LocalDateTime.now().plusHours(1));
        repository.save(activeFootball);

        SportEvent inactiveBasketball = new SportEvent();
        inactiveBasketball.setName("Inactive Basketball");
        inactiveBasketball.setSport("Basketball");
        inactiveBasketball.setStatus(SportEventStatus.INACTIVE);
        inactiveBasketball.setStartTime(LocalDateTime.now().plusHours(3));
        repository.save(inactiveBasketball);

        mockMvc.perform(get("/sport-events/")
                .param("sports", "Football"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/sport-events/")
                .param("sports", "Basketball"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/sport-events/")
                .param("sports", "Football")
                .param("statuses", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].sport", is("Football")))
                .andExpect(jsonPath("$[0].status", is("ACTIVE")));
    }

    @Test
    void createSportEvent_WithMissingRequiredFields_ShouldReturn400() throws Exception {
        String invalidJson = "{}";

        mockMvc.perform(post("/sport-events/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateSportEvent_WithInvalidStatusTransition_ShouldReturn409() throws Exception {
        testEvent.setStatus(SportEventStatus.FINISHED);
        repository.save(testEvent);

        CreateOrUpdateSportEventRequest updateRequest = new CreateOrUpdateSportEventRequest(
                "Updated Event",
                "Tennis",
                SportEventStatus.ACTIVE,
                LocalDateTime.now().plusDays(2));

        String requestJson = objectMapper.writeValueAsString(updateRequest);

        mockMvc.perform(put("/sport-events/{id}", testEvent.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isConflict());
    }

    @Test
    void subscribe_ShouldReturnSseEmitterResponse() throws Exception {
        mockMvc.perform(get("/sport-events/subscribe"))
                .andExpect(status().isOk());
    }

    @Test
    void subscribe_WithFilters_ShouldAcceptParameters() throws Exception {
        mockMvc.perform(get("/sport-events/subscribe")
                .param("sports", "Football", "Basketball")
                .param("statuses", "ACTIVE", "INACTIVE"))
                .andExpect(status().isOk());
    }

    @Test
    void createEvent_ShouldWork_WithSubscriptionServiceEnabled() throws Exception {
        String requestJson = objectMapper.writeValueAsString(createRequest);

        mockMvc.perform(post("/sport-events/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isCreated());

        // Verify event was created
        List<SportEvent> events = repository.findAll();
        assertEquals(2, events.size()); // testEvent from setup + new event
    }

    @Test
    void updateEvent_ShouldWork_WithSubscriptionServiceEnabled() throws Exception {
        CreateOrUpdateSportEventRequest updateRequest = new CreateOrUpdateSportEventRequest(
                "Updated Event",
                "Tennis",
                SportEventStatus.INACTIVE,
                LocalDateTime.now().plusDays(2));

        String requestJson = objectMapper.writeValueAsString(updateRequest);

        mockMvc.perform(put("/sport-events/{id}", testEvent.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk());

        // Verify event was updated
        SportEvent updatedEvent = repository.findById(testEvent.getId()).orElseThrow();
        assertEquals("Updated Event", updatedEvent.getName());
    }

    @Test
    void deleteEvent_ShouldWork_WithSubscriptionServiceEnabled() throws Exception {
        Long eventId = testEvent.getId();

        mockMvc.perform(delete("/sport-events/{id}", eventId))
                .andExpect(status().isNoContent());

        assertTrue(repository.findById(eventId).isEmpty());
    }
}