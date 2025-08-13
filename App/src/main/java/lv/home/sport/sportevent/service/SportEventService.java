package lv.home.sport.sportevent.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import lv.home.sport.sportevent.exception.SportEventNotFoundException;
import lv.home.sport.sportevent.model.dto.CreateOrUpdateSportEventRequest;
import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;
import lv.home.sport.sportevent.repository.SportEventRepository;
import lv.home.sport.sportevent.repository.SportEventSpecifications;

@Service
public class SportEventService {

    private SportEventRepository repository;
    private SportEventStatusTransitionValidator statusChangeValidator;
    private final SportEventSubscriptionService subscriptionService;

    public SportEventService(SportEventRepository repository,
            SportEventStatusTransitionValidator statusChangeValidator,
            SportEventSubscriptionService subscriptionService) {
        this.repository = repository;
        this.statusChangeValidator = statusChangeValidator;
        this.subscriptionService = subscriptionService;
    }

    public List<SportEvent> getAllSportEvents() {
        return this.repository.findAll();
    }

    public Optional<SportEvent> getSportEvent(Long id) {
        return this.repository.findById(id);
    }

    public SportEvent saveSportEvent(CreateOrUpdateSportEventRequest request) {
        SportEvent event = mapToEntity(request);
        SportEvent savedEvent = this.repository.save(event);

        subscriptionService.notifyEventCreated(savedEvent);

        return savedEvent;
    }

    public SportEvent updateSportEvent(CreateOrUpdateSportEventRequest request, Long id) {
        return this.getSportEvent(id)
                .map(event -> {
                    statusChangeValidator.validate(event, request.status());
                    updateEntity(event, request);
                    SportEvent updatedEvent = this.repository.save(event);

                    subscriptionService.notifyEventUpdated(updatedEvent);

                    return updatedEvent;
                })
                .orElseGet(() -> this.saveSportEvent(request));
    }

    public void deleteSportEvent(Long id) {
        this.getSportEvent(id).ifPresent((event) -> {
            subscriptionService.notifyEventDeleted(event);
        });
        this.repository.deleteById(id);
    }

    public List<SportEvent> getAllSportEvents(List<String> sports, List<SportEventStatus> statuses) {
        Specification<SportEvent> spec = Specification
                .allOf(List.of(SportEventSpecifications.hasSports(sports),
                        SportEventSpecifications.hasStatuses(statuses)));

        return this.repository.findAll(spec);
    }

    public SportEvent changeStatus(Long id, SportEventStatus newStatus) {
        SportEvent event = this.getSportEvent(id).orElseThrow(() -> new SportEventNotFoundException());
        statusChangeValidator.validate(event, newStatus);
        event.setStatus(newStatus);
        SportEvent updatedEvent = this.repository.save(event);

        subscriptionService.notifyEventUpdated(updatedEvent);

        return updatedEvent;
    }

    private SportEvent mapToEntity(CreateOrUpdateSportEventRequest request) {
        SportEvent event = new SportEvent();
        updateEntity(event, request);
        return event;
    }

    private void updateEntity(SportEvent event, CreateOrUpdateSportEventRequest request) {
        event.setName(request.name());
        event.setSport(request.sport());
        event.setStartTime(request.startTime());
        event.setStatus(request.status());
    }
}
