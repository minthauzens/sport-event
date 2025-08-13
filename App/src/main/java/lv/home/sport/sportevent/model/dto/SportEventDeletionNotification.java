package lv.home.sport.sportevent.model.dto;

public record SportEventDeletionNotification (
    Long id,
    String name
) implements SportEventNotificationInterface {
    
}
