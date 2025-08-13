package lv.home.sport.sportevent.model.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lv.home.sport.sportevent.model.enums.SportEventStatus;

public record CreateOrUpdateSportEventRequest(
        @NotBlank String name,
        @NotBlank String sport,
        @NotNull SportEventStatus status,
        @NotNull @JsonProperty("start_time") LocalDateTime startTime) {
}
