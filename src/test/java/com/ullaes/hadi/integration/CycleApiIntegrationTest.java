package com.ullaes.hadi.integration;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;

class CycleApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRunFullCycleAndReturnConfirmedVerdict() throws Exception {
        String cycleId = createCycle();

        mockMvc.perform(put("/api/v1/cycles/{cycleId}/hypothesis", cycleId)
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "statement": "Если тренироваться утром, доля пропусков снизится",
                      "expectedOutcome": "Снижение доли пропусков",
                      "metricName": "miss_rate",
                      "metricUnit": "%",
                      "baselineValue": 40.0,
                      "targetThreshold": 20.0,
                      "comparisonOperator": "LESS_THAN_OR_EQUAL",
                      "minimumObservations": 1
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.metricName").value("miss_rate"));

        mockMvc.perform(put("/api/v1/cycles/{cycleId}/action-plan", cycleId)
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "actionDescription": "Тренироваться до 10:00",
                      "frequencyDescription": "Каждый день",
                      "plannedDurationDays": 14,
                      "complianceThresholdPercent": 70.0,
                      "criticalFailureRule": "Без тренировок 7 дней подряд"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.plannedDurationDays").value(14));

        mockMvc.perform(post("/api/v1/cycles/{cycleId}/start", cycleId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("RUNNING"));

        String today = LocalDate.now(ZoneOffset.UTC).toString();
        mockMvc.perform(post("/api/v1/cycles/{cycleId}/observations", cycleId)
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "observationDate": "%s",
                      "actionPerformed": true,
                      "metricValue": 15.0,
                      "note": "Тренировка выполнена"
                    }
                    """.formatted(today)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.metricValue").value(15.0));

        mockMvc.perform(post("/api/v1/cycles/{cycleId}/complete-data-collection", cycleId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DATA_COLLECTION_COMPLETED"));

        mockMvc.perform(post("/api/v1/cycles/{cycleId}/analyze", cycleId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.verdict").value("CONFIRMED"))
            .andExpect(jsonPath("$.observationsCount").value(1));

        mockMvc.perform(get("/api/v1/cycles/{cycleId}/summary", cycleId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cycle.status").value("ANALYZED"))
            .andExpect(jsonPath("$.analysis.verdict").value("CONFIRMED"))
            .andExpect(jsonPath("$.observationStatistics.observationsCount").value(1));
    }

    @Test
    void shouldRejectDuplicateObservationDateForSameCycle() throws Exception {
        String cycleId = createPreparedRunningCycle();
        String today = LocalDate.now(ZoneOffset.UTC).toString();

        mockMvc.perform(post("/api/v1/cycles/{cycleId}/observations", cycleId)
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "observationDate": "%s",
                      "actionPerformed": true,
                      "metricValue": 20.0
                    }
                    """.formatted(today)))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/cycles/{cycleId}/observations", cycleId)
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "observationDate": "%s",
                      "actionPerformed": false,
                      "metricValue": 25.0
                    }
                    """.formatted(today)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    private String createPreparedRunningCycle() throws Exception {
        String cycleId = createCycle();
        mockMvc.perform(put("/api/v1/cycles/{cycleId}/hypothesis", cycleId)
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "statement": "test",
                      "metricName": "metric",
                      "baselineValue": 10.0,
                      "targetThreshold": 5.0,
                      "comparisonOperator": "LESS_THAN_OR_EQUAL",
                      "minimumObservations": 1
                    }
                    """))
            .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/cycles/{cycleId}/action-plan", cycleId)
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "actionDescription": "do action",
                      "frequencyDescription": "daily",
                      "plannedDurationDays": 7,
                      "complianceThresholdPercent": 50.0
                    }
                    """))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/cycles/{cycleId}/start", cycleId))
            .andExpect(status().isOk());
        return cycleId;
    }

    private String createCycle() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/cycles")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "title": "Утренние тренировки",
                      "description": "Проверка гипотезы"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asText();
    }
}
