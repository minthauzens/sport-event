package lv.home.sport.sportevent.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import lv.home.sport.sportevent.exception.SportEventInvalidStatusChangeException;
import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;

@Component
public class SportEventStatusTransitionValidator {

    /**
     * @throws SportEventInvalidStatusChangeException if there is an validation
     *                                                issue in the status change
     *                                                transition
     * 
     * @param event
     * @param newStatus
     */
    public void validate(SportEvent event, SportEventStatus newStatus) {
        SportEventStatus currentStatus = event.getStatus();

        if (currentStatus.equals(newStatus)) {
            return;
        }

        if (SportEventStatus.FINISHED.equals(currentStatus)) {
            throw new SportEventInvalidStatusChangeException(
                    "Sport event is already finished and cannot be changed to any other status");
        }

        if (SportEventStatus.INACTIVE.equals(currentStatus)
                && SportEventStatus.ACTIVE.equals(newStatus)) {
            if (event.getStartTime().isBefore(LocalDateTime.now())) {
                throw new SportEventInvalidStatusChangeException(
                        "Cannot activate event because start time is in the past");
            }
            return;
        } else if (SportEventStatus.ACTIVE.equals(currentStatus) && SportEventStatus.FINISHED.equals(newStatus)) {
            return;
        }

        throw new SportEventInvalidStatusChangeException(
                "Invalid status change from " + currentStatus + " to " + newStatus);
    }
}