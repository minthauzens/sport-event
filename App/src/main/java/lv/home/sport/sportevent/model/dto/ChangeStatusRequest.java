package lv.home.sport.sportevent.model.dto;

import jakarta.validation.constraints.NotNull;
import lv.home.sport.sportevent.model.enums.SportEventStatus;

public record ChangeStatusRequest(@NotNull SportEventStatus status) {

}
