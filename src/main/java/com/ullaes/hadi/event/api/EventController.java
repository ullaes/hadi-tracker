package com.ullaes.hadi.event.api;

import com.ullaes.hadi.event.api.dto.CycleEventResponse;
import com.ullaes.hadi.event.application.CycleEventService;
import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cycles/{cycleId}/events")
public class EventController {

    private final CycleEventService cycleEventService;

    public EventController(CycleEventService cycleEventService) {
        this.cycleEventService = cycleEventService;
    }

    @GetMapping
    public List<CycleEventResponse> getEvents(@PathVariable UUID cycleId) {
        return cycleEventService.getEvents(cycleId);
    }
}
