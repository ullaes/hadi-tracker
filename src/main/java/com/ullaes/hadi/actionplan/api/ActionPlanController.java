package com.ullaes.hadi.actionplan.api;

import com.ullaes.hadi.actionplan.api.dto.ActionPlanRequest;
import com.ullaes.hadi.actionplan.api.dto.ActionPlanResponse;
import com.ullaes.hadi.actionplan.application.ActionPlanService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cycles/{cycleId}/action-plan")
public class ActionPlanController {

    private final ActionPlanService actionPlanService;

    public ActionPlanController(ActionPlanService actionPlanService) {
        this.actionPlanService = actionPlanService;
    }

    @PutMapping
    public ActionPlanResponse saveActionPlan(@PathVariable UUID cycleId, @Valid @RequestBody ActionPlanRequest request) {
        return actionPlanService.saveActionPlan(cycleId, request);
    }

    @GetMapping
    public ActionPlanResponse getActionPlan(@PathVariable UUID cycleId) {
        return actionPlanService.getActionPlan(cycleId);
    }
}
