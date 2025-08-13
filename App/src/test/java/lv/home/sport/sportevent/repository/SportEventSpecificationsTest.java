package lv.home.sport.sportevent.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.domain.Specification;

import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;

@DataJpaTest
class SportEventSpecificationsTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SportEventRepository repository;

    private SportEvent footballEvent;
    private SportEvent basketballEvent;
    private SportEvent tennisEvent;

    @BeforeEach
    void setUp() {
        footballEvent = createAndPersistEvent("Football Match", "Football", SportEventStatus.ACTIVE);
        basketballEvent = createAndPersistEvent("Basketball Game", "Basketball", SportEventStatus.INACTIVE);
        tennisEvent = createAndPersistEvent("Tennis Tournament", "Tennis", SportEventStatus.FINISHED);
    }

    @Test
    void hasSports_WithValidSports_ShouldReturnMatchingEvents() {

        List<String> sports = Arrays.asList("Football", "Basketball");
        Specification<SportEvent> spec = SportEventSpecifications.hasSports(sports);

        List<SportEvent> result = repository.findAll(spec);

        assertEquals(2, result.size());
        assertTrue(result.contains(footballEvent));
        assertTrue(result.contains(basketballEvent));
        assertFalse(result.contains(tennisEvent));
    }

    @Test
    void hasSports_WithEmptyList_ShouldReturnAllEvents() {
        Specification<SportEvent> spec = SportEventSpecifications.hasSports(Collections.emptyList());

        List<SportEvent> result = repository.findAll(spec);

        assertEquals(3, result.size());
    }

    @Test
    void hasSports_WithNull_ShouldReturnAllEvents() {
        Specification<SportEvent> spec = SportEventSpecifications.hasSports(null);

        List<SportEvent> result = repository.findAll(spec);

        assertEquals(3, result.size());
    }

    @Test
    void hasStatuses_WithValidStatuses_ShouldReturnMatchingEvents() {
        List<SportEventStatus> statuses = Arrays.asList(SportEventStatus.ACTIVE, SportEventStatus.FINISHED);
        Specification<SportEvent> spec = SportEventSpecifications.hasStatuses(statuses);

        List<SportEvent> result = repository.findAll(spec);

        assertEquals(2, result.size());
        assertTrue(result.contains(footballEvent));
        assertTrue(result.contains(tennisEvent));
        assertFalse(result.contains(basketballEvent));
    }

    @Test
    void hasStatuses_WithEmptyList_ShouldReturnAllEvents() {
        Specification<SportEvent> spec = SportEventSpecifications.hasStatuses(Collections.emptyList());

        List<SportEvent> result = repository.findAll(spec);

        assertEquals(3, result.size());
    }

    @Test
    void hasStatuses_WithNull_ShouldReturnAllEvents() {
        Specification<SportEvent> spec = SportEventSpecifications.hasStatuses(null);

        List<SportEvent> result = repository.findAll(spec);

        assertEquals(3, result.size());
    }

    @Test
    void combinedSpecifications_ShouldWorkTogether() {
        List<String> sports = Arrays.asList("Football");
        List<SportEventStatus> statuses = Arrays.asList(SportEventStatus.ACTIVE);

        Specification<SportEvent> spec = Specification.allOf(
                SportEventSpecifications.hasSports(sports),
                SportEventSpecifications.hasStatuses(statuses));

        List<SportEvent> result = repository.findAll(spec);

        assertEquals(1, result.size());
        assertEquals(footballEvent, result.get(0));
    }

    private SportEvent createAndPersistEvent(String name, String sport, SportEventStatus status) {
        SportEvent event = new SportEvent();
        event.setName(name);
        event.setSport(sport);
        event.setStatus(status);
        event.setStartTime(LocalDateTime.now().plusHours(1));
        return entityManager.persistAndFlush(event);
    }
}