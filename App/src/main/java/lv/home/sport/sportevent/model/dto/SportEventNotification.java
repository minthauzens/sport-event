package lv.home.sport.sportevent.model.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import lv.home.sport.sportevent.model.enums.SportEventStatus;

public record SportEventNotification(
    Long id,
    String name,
    String sport,
    SportEventStatus status,
    @JsonProperty("start_time")
    LocalDateTime startTime
) implements SportEventNotificationInterface {
}
