package com.ullaes.hadi.inmemory;

import static org.assertj.core.api.Assertions.assertThat;

import com.ullaes.hadi.cycle.api.dto.CreateCycleRequest;
import com.ullaes.hadi.cycle.api.dto.CycleResponse;
import com.ullaes.hadi.cycle.application.CycleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("in-memory")
class InMemoryStorageSmokeTest {

    @Autowired
    private CycleService cycleService;

    @Test
    void shouldCreateAndReadCycleUsingInMemoryStore() {
        CycleResponse created = cycleService.createCycle(new CreateCycleRequest("In-memory cycle", "smoke test"));

        assertThat(created.id()).isNotNull();
        assertThat(cycleService.getCycle(created.id()).title()).isEqualTo("In-memory cycle");
        assertThat(cycleService.getCycles(null)).isNotEmpty();
    }
}
