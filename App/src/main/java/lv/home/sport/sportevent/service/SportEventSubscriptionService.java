package lv.home.sport.sportevent.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import lv.home.sport.sportevent.model.dto.SportEventDeletionNotification;
import lv.home.sport.sportevent.model.dto.SportEventNotification;
import lv.home.sport.sportevent.model.dto.SportEventNotificationInterface;
import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;

@Service
public class SportEventSubscriptionService {

    public static final String EVENT_CREATED = "sport-event-created";
    public static final String EVENT_UPDATED = "sport-event-updated";
    public static final String EVENT_DELETED = "sport-event-deleted";

    private final Logger LOG = LoggerFactory.getLogger(SportEventSubscriptionService.class);
    private final List<SportEventSubscription> subscriptions = new ArrayList<>();

    public SseEmitter subscribe(List<String> sports, List<SportEventStatus> statuses) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        SportEventSubscription subscription = new SportEventSubscription(emitter, sports, statuses);
        subscriptions.add(subscription);

        emitter.onCompletion(() -> subscriptions.remove(subscription));
        emitter.onTimeout(() -> subscriptions.remove(subscription));
        emitter.onError((ex) -> {
            LOG.error(ex.getMessage());
            subscriptions.remove(subscription);
        });

        try {
            emitter.send(SseEmitter.event().name("init").data("connected"));
        } catch (IOException e) {
            emitter.completeWithError(e);
        }

        return emitter;
    }

    public void notifyEventCreated(SportEvent event) {
        SportEventNotification notification = new SportEventNotification(
                event.getId(), event.getName(), event.getSport(), event.getStatus(), event.getStartTime());

        sendNotification(EVENT_CREATED, notification, event);
    }

    public void notifyEventUpdated(SportEvent event) {
        SportEventNotification notification = new SportEventNotification(
                event.getId(), event.getName(), event.getSport(), event.getStatus(), event.getStartTime());

        sendNotification(EVENT_UPDATED, notification, event);
    }

    public void notifyEventDeleted(SportEvent event) {
        SportEventDeletionNotification notification = new SportEventDeletionNotification(event.getId(), event.getName());
        
        sendNotification(EVENT_DELETED, notification, event);
    }

    private void sendNotification(String eventName, SportEventNotificationInterface notification, SportEvent event) {
        subscriptions.forEach(subscription -> {
            if (subscription.matches(event)) {
                try {
                    subscription.getEmitter().send(
                            SseEmitter.event()
                                    .name(eventName)
                                    .data(notification));
                } catch (Exception ex) {
                    LOG.error(eventName, ex);
                    subscriptions.remove(subscription);
                }
            }
        });
    }

    public List<SportEventSubscription> getEventSubscriptionsForTesting() {
        return this.subscriptions;
    }

    public static class SportEventSubscription {
        private final SseEmitter emitter;
        private final List<String> sports;
        private final List<SportEventStatus> statuses;

        public SportEventSubscription(SseEmitter emitter, List<String> sports, List<SportEventStatus> statuses) {
            this.emitter = emitter;
            this.sports = sports;
            this.statuses = statuses;
        }

        public SseEmitter getEmitter() {
            return this.emitter;
        }

        public boolean matches(SportEvent event) {
            boolean matchesSport = this.sports == null || this.sports.isEmpty()
                    || this.sports.contains(event.getSport());
            boolean matchesStatus = this.statuses == null || this.statuses.isEmpty()
                    || this.statuses.contains(event.getStatus());

            return matchesSport && matchesStatus;
        }
    }
}
