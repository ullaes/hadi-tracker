package com.ullaes.hadi.observation.api;

import com.ullaes.hadi.observation.api.dto.CreateObservationRequest;
import com.ullaes.hadi.observation.api.dto.ObservationResponse;
import com.ullaes.hadi.observation.api.dto.UpdateObservationRequest;
import com.ullaes.hadi.observation.application.ObservationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cycles/{cycleId}/observations")
public class ObservationController {

    private final ObservationService observationService;

    public ObservationController(ObservationService observationService) {
        this.observationService = observationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationResponse addObservation(
        @PathVariable UUID cycleId,
        @Valid @RequestBody CreateObservationRequest request
    ) {
        return observationService.addObservation(cycleId, request);
    }

    @GetMapping
    public List<ObservationResponse> getObservations(@PathVariable UUID cycleId) {
        return observationService.getObservations(cycleId);
    }

    @PatchMapping("/{observationId}")
    public ObservationResponse updateObservation(
        @PathVariable UUID cycleId,
        @PathVariable UUID observationId,
        @Valid @RequestBody UpdateObservationRequest request
    ) {
        return observationService.updateObservation(cycleId, observationId, request);
    }

    @DeleteMapping("/{observationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteObservation(@PathVariable UUID cycleId, @PathVariable UUID observationId) {
        observationService.deleteObservation(cycleId, observationId);
    }
}
