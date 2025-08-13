package lv.home.sport.sportevent.service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import lv.home.sport.sportevent.exception.SportEventNotFoundException;
import lv.home.sport.sportevent.model.dto.CreateOrUpdateSportEventRequest;
import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;
import lv.home.sport.sportevent.repository.SportEventRepository;

@ExtendWith(MockitoExtension.class)
class SportEventServiceTest {

    @Mock
    private SportEventRepository repository;

    @Mock
    private SportEventStatusTransitionValidator statusChangeValidator;
    @Mock
    private SportEventSubscriptionService subscriptionService;

    private SportEventService service;

    private SportEvent testEvent;
    private CreateOrUpdateSportEventRequest testRequest;

    @BeforeEach
    void setUp() {
        service = new SportEventService(repository, statusChangeValidator, subscriptionService);

        testEvent = new SportEvent();
        testEvent.setId(1L);
        testEvent.setName("Test Championship");
        testEvent.setSport("Football");
        testEvent.setStatus(SportEventStatus.INACTIVE);
        testEvent.setStartTime(LocalDateTime.now().plusDays(1));

        testRequest = new CreateOrUpdateSportEventRequest(
                "Test Event",
                "Basketball",
                SportEventStatus.INACTIVE,
                LocalDateTime.now().plusHours(2));
    }

    @Test
    void getAllSportEvents_ShouldReturnAllEvents() {
        List<SportEvent> expectedEvents = Arrays.asList(testEvent);
        when(repository.findAll()).thenReturn(expectedEvents);

        List<SportEvent> result = service.getAllSportEvents();

        assertEquals(expectedEvents, result);
        verify(repository).findAll();
    }

    @Test
    void getSportEvent_WithValidId_ShouldReturnEvent() {
        Long eventId = 1L;
        when(repository.findById(eventId)).thenReturn(Optional.of(testEvent));

        Optional<SportEvent> result = service.getSportEvent(eventId);

        assertTrue(result.isPresent());
        assertEquals(testEvent, result.get());
        verify(repository).findById(eventId);
    }

    @Test
    void getSportEvent_WithInvalidId_ShouldReturnEmpty() {
        Long eventId = 999L;
        when(repository.findById(eventId)).thenReturn(Optional.empty());

        Optional<SportEvent> result = service.getSportEvent(eventId);

        assertTrue(result.isEmpty());
        verify(repository).findById(eventId);
    }

    @Test
    void saveSportEvent_ShouldCreateAndSaveNewEvent() {
        SportEvent savedEvent = new SportEvent();
        savedEvent.setId(1L);
        savedEvent.setName(testRequest.name());
        savedEvent.setSport(testRequest.sport());
        savedEvent.setStatus(testRequest.status());
        savedEvent.setStartTime(testRequest.startTime());

        when(repository.save(any(SportEvent.class))).thenReturn(savedEvent);

        SportEvent result = service.saveSportEvent(testRequest);

        assertNotNull(result);
        assertEquals(savedEvent.getId(), result.getId());
        assertEquals(testRequest.name(), result.getName());
        assertEquals(testRequest.sport(), result.getSport());
        assertEquals(testRequest.status(), result.getStatus());
        assertEquals(testRequest.startTime(), result.getStartTime());

        verify(repository).save(any(SportEvent.class));
    }

    @Test
    void updateSportEvent_WithExistingEvent_ShouldUpdateAndSave() {
        Long eventId = 1L;
        when(repository.findById(eventId)).thenReturn(Optional.of(testEvent));
        doNothing().when(statusChangeValidator).validate(testEvent, testRequest.status());
        when(repository.save(testEvent)).thenReturn(testEvent);

        SportEvent result = service.updateSportEvent(testRequest, eventId);

        assertNotNull(result);
        assertEquals(testRequest.name(), testEvent.getName());
        assertEquals(testRequest.sport(), testEvent.getSport());
        assertEquals(testRequest.status(), testEvent.getStatus());
        assertEquals(testRequest.startTime(), testEvent.getStartTime());

        verify(repository).findById(eventId);
        verify(statusChangeValidator).validate(testEvent, testRequest.status());
        verify(repository).save(testEvent);
    }

    @Test
    void updateSportEvent_WithNonExistingEvent_ShouldCreateNewEvent() {
        Long eventId = 999L;
        SportEvent newEvent = new SportEvent();
        newEvent.setName(testRequest.name());
        newEvent.setSport(testRequest.sport());
        newEvent.setStatus(testRequest.status());
        newEvent.setStartTime(testRequest.startTime());

        when(repository.findById(eventId)).thenReturn(Optional.empty());
        when(repository.save(any(SportEvent.class))).thenReturn(newEvent);

        SportEvent result = service.updateSportEvent(testRequest, eventId);

        assertNotNull(result);
        assertEquals(testRequest.name(), result.getName());
        assertEquals(testRequest.sport(), result.getSport());
        assertEquals(testRequest.status(), result.getStatus());
        assertEquals(testRequest.startTime(), result.getStartTime());

        verify(repository).findById(eventId);
        verify(repository).save(any(SportEvent.class));
        verifyNoInteractions(statusChangeValidator);
    }

    @Test
    void deleteSportEvent_ShouldCallRepositoryDelete() {
        Long eventId = 1L;

        service.deleteSportEvent(eventId);

        verify(repository).deleteById(eventId);
    }

    @Test
    void getAllSportEventsWithFilters_ShouldUseSpecifications() {
        List<String> sports = Arrays.asList("Football", "Basketball");
        List<SportEventStatus> statuses = Arrays.asList(SportEventStatus.ACTIVE, SportEventStatus.INACTIVE);
        List<SportEvent> expectedEvents = Arrays.asList(testEvent);

        when(repository.findAll(any(Specification.class))).thenReturn(expectedEvents);

        List<SportEvent> result = service.getAllSportEvents(sports, statuses);

        assertEquals(expectedEvents, result);
        verify(repository).findAll(any(Specification.class));
    }

    @Test
    void getAllSportEventsWithFilters_WithNullParameters_ShouldHandleGracefully() {
        List<SportEvent> expectedEvents = Arrays.asList(testEvent);
        when(repository.findAll(any(Specification.class))).thenReturn(expectedEvents);

        List<SportEvent> result = service.getAllSportEvents(null, null);

        assertEquals(expectedEvents, result);
        verify(repository).findAll(any(Specification.class));
    }

    @Test
    void changeStatus_WithValidEvent_ShouldUpdateStatus() {
        Long eventId = 1L;
        SportEventStatus newStatus = SportEventStatus.ACTIVE;

        when(repository.findById(eventId)).thenReturn(Optional.of(testEvent));
        doNothing().when(statusChangeValidator).validate(testEvent, newStatus);
        when(repository.save(testEvent)).thenReturn(testEvent);

        SportEvent result = service.changeStatus(eventId, newStatus);

        assertNotNull(result);
        assertEquals(newStatus, testEvent.getStatus());

        verify(repository).findById(eventId);
        verify(statusChangeValidator).validate(testEvent, newStatus);
        verify(repository).save(testEvent);
    }

    @Test
    void changeStatus_WithInvalidEventId_ShouldThrowException() {
        Long eventId = 999L;
        SportEventStatus newStatus = SportEventStatus.ACTIVE;

        when(repository.findById(eventId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(SportEventNotFoundException.class,
                () -> service.changeStatus(eventId, newStatus));

        verify(repository).findById(eventId);
        verifyNoInteractions(statusChangeValidator);
        verify(repository, never()).save(any());
    }

    @Test
    void changeStatus_WithInvalidStatusTransition_ShouldThrowException() {
        Long eventId = 1L;
        SportEventStatus newStatus = SportEventStatus.ACTIVE;

        when(repository.findById(eventId)).thenReturn(Optional.of(testEvent));
        doThrow(new RuntimeException("Invalid status transition"))
                .when(statusChangeValidator).validate(testEvent, newStatus);

        // When & Then
        assertThrows(RuntimeException.class,
                () -> service.changeStatus(eventId, newStatus));

        verify(repository).findById(eventId);
        verify(statusChangeValidator).validate(testEvent, newStatus);
        verify(repository, never()).save(any());
    }

    @Test
    void updateSportEvent_WithValidationFailure_ShouldThrowException() {
        Long eventId = 1L;
        when(repository.findById(eventId)).thenReturn(Optional.of(testEvent));
        doThrow(new RuntimeException("Status validation failed"))
                .when(statusChangeValidator).validate(testEvent, testRequest.status());

        // When & Then
        assertThrows(RuntimeException.class,
                () -> service.updateSportEvent(testRequest, eventId));

        verify(repository).findById(eventId);
        verify(statusChangeValidator).validate(testEvent, testRequest.status());
        verify(repository, never()).save(any());
    }

    @Test
    void saveSportEvent_ShouldMapAllFieldsCorrectly() {
        when(repository.save(any(SportEvent.class))).thenAnswer(invocation -> {
            SportEvent savedEvent = invocation.getArgument(0);
            savedEvent.setId(1L); // Simulate database ID assignment
            return savedEvent;
        });

        SportEvent result = service.saveSportEvent(testRequest);

        assertNotNull(result);
        assertEquals(testRequest.name(), result.getName());
        assertEquals(testRequest.sport(), result.getSport());
        assertEquals(testRequest.status(), result.getStatus());
        assertEquals(testRequest.startTime(), result.getStartTime());

        verify(repository).save(argThat(event -> event.getName().equals(testRequest.name()) &&
                event.getSport().equals(testRequest.sport()) &&
                event.getStatus().equals(testRequest.status()) &&
                event.getStartTime().equals(testRequest.startTime())));
    }

    @Test
    void saveSportEvent_ShouldNotifySubscribers() {
        SportEvent savedEvent = new SportEvent();
        savedEvent.setId(1L);
        savedEvent.setName(testRequest.name());

        when(repository.save(any(SportEvent.class))).thenReturn(savedEvent);

        SportEvent result = service.saveSportEvent(testRequest);

        verify(subscriptionService).notifyEventCreated(savedEvent);
        assertNotNull(result);
    }

    @Test
    void updateSportEvent_WithExistingEvent_ShouldNotifySubscribers() {
        Long eventId = 1L;
        when(repository.findById(eventId)).thenReturn(Optional.of(testEvent));
        doNothing().when(statusChangeValidator).validate(testEvent, testRequest.status());
        when(repository.save(testEvent)).thenReturn(testEvent);

        SportEvent result = service.updateSportEvent(testRequest, eventId);

        verify(subscriptionService).notifyEventUpdated(testEvent);
        assertNotNull(result);
    }

    @Test
    void changeStatus_ShouldNotifySubscribers() {
        Long eventId = 1L;
        SportEventStatus newStatus = SportEventStatus.ACTIVE;

        when(repository.findById(eventId)).thenReturn(Optional.of(testEvent));
        doNothing().when(statusChangeValidator).validate(testEvent, newStatus);
        when(repository.save(testEvent)).thenReturn(testEvent);

        SportEvent result = service.changeStatus(eventId, newStatus);

        verify(subscriptionService).notifyEventUpdated(testEvent);
        assertNotNull(result);
    }

    @Test
    void deleteSportEvent_WithExistingEvent_ShouldNotifySubscribers() {
        Long eventId = 1L;
        when(repository.findById(eventId)).thenReturn(Optional.of(testEvent));

        service.deleteSportEvent(eventId);

        verify(subscriptionService).notifyEventDeleted(testEvent);
        verify(repository).deleteById(eventId);
    }

    @Test
    void deleteSportEvent_WithNonExistingEvent_ShouldNotNotifySubscribers() {
        Long eventId = 999L;
        when(repository.findById(eventId)).thenReturn(Optional.empty());

        service.deleteSportEvent(eventId);

        verify(subscriptionService, never()).notifyEventDeleted(any());
        verify(repository).deleteById(eventId);
    }
}