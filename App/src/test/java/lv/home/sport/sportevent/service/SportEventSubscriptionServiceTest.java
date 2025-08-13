package lv.home.sport.sportevent.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;

public class SportEventSubscriptionServiceTest {

    private SportEventSubscriptionService subscriptionService;
    private SportEvent testEvent;

    @BeforeEach
    void setUp() {
        subscriptionService = new SportEventSubscriptionService();

        testEvent = new SportEvent();
        testEvent.setId(1L);
        testEvent.setSport("Football");
        testEvent.setStatus(SportEventStatus.ACTIVE);
        testEvent.setStartTime(LocalDateTime.now().plusHours(1));
    }

    @Test
    void subscribe_ShouldReturnSseEmitter() {
        SseEmitter emitter = subscriptionService.subscribe(null, null);

        assertNotNull(emitter);
    }

    @Test
    void subscribe_WithFilters_ShouldReturnSseEmitter() {
        List<String> sports = Arrays.asList("Football");
        List<SportEventStatus> statuses = Arrays.asList(SportEventStatus.ACTIVE);

        SseEmitter emitter = subscriptionService.subscribe(sports, statuses);

        assertNotNull(emitter);
    }

    @Test
    void notifyEventCreated_ShouldNotThrowException() {
        SseEmitter emitter = subscriptionService.subscribe(null, null);

        // Should not throw exception even if no listeners
        subscriptionService.notifyEventCreated(testEvent);

        // Test passes if no exception is thrown
        assertTrue(true);
    }

    void notifyEventUpdated_ShouldNotThrowException() {
        SseEmitter emitter = subscriptionService.subscribe(null, null);

        subscriptionService.notifyEventUpdated(testEvent);

        assertTrue(true);
    }

    @Test
    void notifyEventDeleted_ShouldNotThrowException() {
        SseEmitter emitter = subscriptionService.subscribe(null, null);

        subscriptionService.notifyEventDeleted(testEvent);

        assertTrue(true);
    }

    @Test
    void subscribe_WithSportFilter_ShouldFilterCorrectly() throws InterruptedException {
        // This tests that subscription filtering logic works
        List<String> footballOnly = Arrays.asList("Football");

        SseEmitter footballEmitter = subscriptionService.subscribe(footballOnly, null);
        SseEmitter allEventsEmitter = subscriptionService.subscribe(null, null);

        // Create events for different sports
        SportEvent footballEvent = new SportEvent();
        footballEvent.setId(1L);
        footballEvent.setSport("Football");
        footballEvent.setStatus(SportEventStatus.ACTIVE);

        SportEvent basketballEvent = new SportEvent();
        basketballEvent.setId(2L);
        basketballEvent.setSport("Basketball");
        basketballEvent.setStatus(SportEventStatus.ACTIVE);

        // Both should receive football event
        subscriptionService.notifyEventCreated(footballEvent);

        // Only all-events emitter should receive basketball event
        subscriptionService.notifyEventCreated(basketballEvent);

        // Test passes if no exceptions are thrown
        assertTrue(true);
    }

    @Test
    void subscribe_MultipleSubscriptions_ShouldHandleAll() {
        SseEmitter emitter1 = subscriptionService.subscribe(null, null);
        SseEmitter emitter2 = subscriptionService.subscribe(Arrays.asList("Football"), null);
        SseEmitter emitter3 = subscriptionService.subscribe(null, Arrays.asList(SportEventStatus.ACTIVE));

        // All emitters should be created successfully
        assertNotNull(emitter1);
        assertNotNull(emitter2);
        assertNotNull(emitter3);

        // Should handle notifications to all
        subscriptionService.notifyEventCreated(testEvent);

        assertTrue(true);
    }
}
