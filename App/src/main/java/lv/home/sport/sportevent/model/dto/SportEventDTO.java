package lv.home.sport.sportevent.model.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;

public record SportEventDTO(
        Long id,
        String name,
        String sport,
        @JsonProperty("start_time") LocalDateTime startTime,
        SportEventStatus status) {
            
    public static SportEventDTO toResponse(SportEvent event) {
        return new SportEventDTO(
                event.getId(),
                event.getName(),
                event.getSport(),
                event.getStartTime(),
                event.getStatus());
    }
}