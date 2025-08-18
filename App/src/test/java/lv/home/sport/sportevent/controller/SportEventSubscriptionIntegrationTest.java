
package lv.home.sport.sportevent.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.fasterxml.jackson.databind.ObjectMapper;

import lv.home.sport.sportevent.model.dto.CreateOrUpdateSportEventRequest;
import lv.home.sport.sportevent.model.enums.SportEventStatus;
import lv.home.sport.sportevent.repository.SportEventRepository;
import lv.home.sport.sportevent.service.SportEventService;
import lv.home.sport.sportevent.service.SportEventSubscriptionService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SportEventSubscriptionIntegrationTest {
    private final Logger LOG = LoggerFactory.getLogger(SportEventSubscriptionIntegrationTest.class);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SportEventRepository repository;

    @Autowired
    private SportEventSubscriptionService subscriptionService;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        subscriptionService.getEventSubscriptionsForTesting().clear();
    }

    @AfterEach
    void tearDown() {
        repository.deleteAll();

        subscriptionService.getEventSubscriptionsForTesting()
                .forEach(subscription -> subscription.getEmitter().complete());
                
        subscriptionService.getEventSubscriptionsForTesting().clear();
    }

    @Test
    void createEvent_ShouldTriggerNotification() throws Exception {
        LOG.warn("createEvent_ShouldTriggerNotification");
        TestSseEmitter emitter = getEmitter(null, null);

        String json = getRequestBodyJson(
                "Test Event",
                "Football",
                SportEventStatus.INACTIVE,
                LocalDateTime.now().plusHours(1));

                #  asdasdasd asd 
        mockMvc.perform(post("/sport-events/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated());

        String event = emitter.getLastEvent(2000);
        assertNotNull(event);
        assertTrue(event.contains(SportEventSubscriptionService.EVENT_CREATED));
        assertTrue(event.contains("Test Event"));
    }

    @Test
    void multipleEmitters_ShouldReceiveNotifications() throws Exception {
        TestSseEmitter emitter1 = getEmitter(null, null);
        TestSseEmitter emitter2 = getEmitter(null, null);

        String json = getRequestBodyJson(
                "Multi Subscriber Event",
                "Basketball",
                SportEventStatus.ACTIVE,
                LocalDateTime.now().plusHours(2));

        mockMvc.perform(post("/sport-events/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated());

        assertNotNull(emitter1.getLastEvent());
        assertNotNull(emitter2.getLastEvent());
        assertTrue(emitter1.getLastEvent().contains("Multi Subscriber Event"));
        assertTrue(emitter1.getLastEvent().contains(SportEventSubscriptionService.EVENT_CREATED));
        assertTrue(emitter2.getLastEvent().contains("Multi Subscriber Event"));
        assertTrue(emitter2.getLastEvent().contains(SportEventSubscriptionService.EVENT_CREATED));
    }

    @Test
    void filteredEmitters_ShouldReceiveCorrectEvents() throws Exception {
        TestSseEmitter footballEmitter = getEmitter(List.of("Football"), null);
        TestSseEmitter activeEmitter = getEmitter(null, List.of(SportEventStatus.ACTIVE));

        String footballJson = getRequestBodyJson(
                "Football Active",
                "Football",
                SportEventStatus.ACTIVE,
                LocalDateTime.now().plusHours(1));
        String basketBallJson = getRequestBodyJson(
                "Basketball Inactive",
                "Basketball",
                SportEventStatus.INACTIVE,
                LocalDateTime.now().plusHours(1));

        mockMvc.perform(post("/sport-events/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(footballJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/sport-events/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(basketBallJson))
                .andExpect(status().isCreated());

        // Filtering should work
        assertTrue(footballEmitter.getLastEvent().contains("Football Active"));
        assertTrue(activeEmitter.getLastEvent().contains("Football Active"));
        assertFalse(activeEmitter.getLastEvent().contains("Basketball Inactive"));
    }

    private String getRequestBodyJson(String name, String sport, SportEventStatus status, LocalDateTime startTime)
            throws Exception {
        CreateOrUpdateSportEventRequest request = new CreateOrUpdateSportEventRequest(
                name,
                sport,
                status,
                startTime);

        String json = objectMapper.writeValueAsString(request);

        return json;
    }

    private TestSseEmitter getEmitter(List<String> sports, List<SportEventStatus> statuses) {
        TestSseEmitter testEmitter = new TestSseEmitter();
        SportEventSubscriptionService.SportEventSubscription subscription = new SportEventSubscriptionService.SportEventSubscription(
                testEmitter, sports, statuses);
        subscriptionService.getEventSubscriptionsForTesting().add(subscription);

        return testEmitter;
    }

    private static class TestSseEmitter extends SseEmitter {
        private String lastEvent;
        private final CountDownLatch latch = new CountDownLatch(1);

        public TestSseEmitter() {
            super(0L);
        }

        @Override
        public void send(SseEventBuilder builder) throws IOException {
            Set<ResponseBodyEmitter.DataWithMediaType> dataSet = builder.build();

            StringBuilder sb = new StringBuilder();
            for (ResponseBodyEmitter.DataWithMediaType data : dataSet) {
                Object payload = data.getData();
                if (payload != null) {
                    sb.append(payload.toString());
                }
            }

            this.lastEvent = sb.toString();
            latch.countDown();
        }

        public String getLastEvent() throws InterruptedException {
            return getLastEvent(2000);
        }

        public String getLastEvent(long timeoutMillis) throws InterruptedException {
            latch.await(timeoutMillis, TimeUnit.MILLISECONDS);
            return lastEvent;
        }
    }
}