package lv.home.sport.sportevent.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.validation.Valid;
import lv.home.sport.sportevent.exception.SportEventNotFoundException;
import lv.home.sport.sportevent.model.dto.ChangeStatusRequest;
import lv.home.sport.sportevent.model.dto.CreateOrUpdateSportEventRequest;
import lv.home.sport.sportevent.model.dto.SportEventDTO;
import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;
import lv.home.sport.sportevent.service.SportEventService;
import lv.home.sport.sportevent.service.SportEventSubscriptionService;

@RestController
@RequestMapping("/sport-events")
public class SportEventController {

    private SportEventService service;
    private SportEventSubscriptionService subscriptionService;

    public SportEventController(SportEventService service, SportEventSubscriptionService subscriptionService) {
        this.service = service;
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/")
    public ResponseEntity<List<SportEventDTO>> getAllSportEvents(
            @RequestParam(required = false) List<String> sports,
            @RequestParam(required = false) List<SportEventStatus> statuses) {
        List<SportEventDTO> dtos = this.service.getAllSportEvents(sports, statuses).stream()
                .map(SportEventDTO::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SportEventDTO> getSportEventById(@PathVariable Long id) {
        SportEvent event = this.service.getSportEvent(id)
                .orElseThrow(() -> new SportEventNotFoundException());

        return ResponseEntity.ok(SportEventDTO.toResponse(event));
    }

    @PostMapping("/")
    public ResponseEntity<SportEventDTO> newSportEvent(@Valid @RequestBody CreateOrUpdateSportEventRequest request) {
        return new ResponseEntity<>(SportEventDTO.toResponse(this.service.saveSportEvent(request)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SportEventDTO> updateSportEvent(@Valid @RequestBody CreateOrUpdateSportEventRequest request,
            @PathVariable Long id) {
        return ResponseEntity.ok(SportEventDTO.toResponse(service.updateSportEvent(request, id)));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<SportEventDTO> changeStatus(@PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest request) {
        return ResponseEntity.ok(SportEventDTO.toResponse(service.changeStatus(id, request.status())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSportEvent(@PathVariable Long id) {
        this.service.deleteSportEvent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/subscribe")
    public SseEmitter subscribe(
            @RequestParam(required = false) List<String> sports,
            @RequestParam(required = false) List<SportEventStatus> statuses) {
        return subscriptionService.subscribe(sports, statuses);
    }
}
