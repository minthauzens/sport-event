package lv.home.sport.sportevent.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lv.home.sport.sportevent.exception.SportEventInvalidStatusChangeException;
import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;

class SportEventStatusTransitionValidatorTest {

    private SportEventStatusTransitionValidator validator;
    private SportEvent event;

    @BeforeEach
    void setUp() {
        validator = new SportEventStatusTransitionValidator();
        event = new SportEvent();
        event.setId(1L);
        event.setName("Test Event");
        event.setSport("Football");
    }

    @Test
    void validate_InactiveToActive_WithFutureStartTime_ShouldPass() {
        event.setStatus(SportEventStatus.INACTIVE);
        event.setStartTime(LocalDateTime.now().plusHours(1));

        assertDoesNotThrow(() -> validator.validate(event, SportEventStatus.ACTIVE));
    }

    @Test
    void validate_InactiveToActive_WithPastStartTime_ShouldThrowException() {
        event.setStatus(SportEventStatus.INACTIVE);
        event.setStartTime(LocalDateTime.now().minusHours(1));

        SportEventInvalidStatusChangeException exception = assertThrows(
            SportEventInvalidStatusChangeException.class,
            () -> validator.validate(event, SportEventStatus.ACTIVE)
        );
        
        assertTrue(exception.getMessage().contains("start time is in the past"));
    }

    @Test
    void validate_ActiveToFinished_ShouldPass() {
        event.setStatus(SportEventStatus.ACTIVE);
        event.setStartTime(LocalDateTime.now().minusHours(1));

        assertDoesNotThrow(() -> validator.validate(event, SportEventStatus.FINISHED));
    }

    @Test
    void validate_FinishedToAnyStatus_ShouldThrowException() {
        event.setStatus(SportEventStatus.FINISHED);
        event.setStartTime(LocalDateTime.now().minusHours(2));

        SportEventInvalidStatusChangeException exception = assertThrows(
            SportEventInvalidStatusChangeException.class,
            () -> validator.validate(event, SportEventStatus.ACTIVE)
        );
        
        assertTrue(exception.getMessage().contains("already finished"));
    }

    @Test
    void validate_InactiveToFinished_ShouldThrowException() {
        event.setStatus(SportEventStatus.INACTIVE);
        event.setStartTime(LocalDateTime.now().plusHours(1));

        SportEventInvalidStatusChangeException exception = assertThrows(
            SportEventInvalidStatusChangeException.class,
            () -> validator.validate(event, SportEventStatus.FINISHED)
        );
        
        assertTrue(exception.getMessage().contains("Invalid status change"));
    }

    @Test
    void validate_ActiveToInactive_ShouldThrowException() {
        event.setStatus(SportEventStatus.ACTIVE);
        event.setStartTime(LocalDateTime.now().minusHours(1));

        SportEventInvalidStatusChangeException exception = assertThrows(
            SportEventInvalidStatusChangeException.class,
            () -> validator.validate(event, SportEventStatus.INACTIVE)
        );
        
        assertTrue(exception.getMessage().contains("Invalid status change"));
    }

    @Test
    void validate_SameStatus_ShouldPass() {
        event.setStatus(SportEventStatus.INACTIVE);
        event.setStartTime(LocalDateTime.now().plusHours(1));

        assertDoesNotThrow(
            () -> validator.validate(event, SportEventStatus.INACTIVE)
        );
        
    }
}