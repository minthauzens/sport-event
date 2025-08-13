package lv.home.sport.sportevent.repository;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;

public class SportEventSpecifications {
    public static Specification<SportEvent> hasSports(List<String> sports) {
        return (root, query, cb) -> {
            if (sports == null || sports.isEmpty())
                return null;
            return root.get("sport").in(sports);
        };
    }

    public static Specification<SportEvent> hasStatuses(List<SportEventStatus> statuses) {
        return (root, query, cb) -> {
            if (statuses == null || statuses.isEmpty())
                return null;
            return root.get("status").in(statuses);
        };
    }
}
