package com.ullaes.hadi.cycle.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.ullaes.hadi.common.error.InvalidStateTransitionException;
import org.junit.jupiter.api.Test;

class CycleStateMachineTest {

    private final CycleStateMachine stateMachine = new CycleStateMachine();

    @Test
    void shouldAllowHappyPathTransitions() {
        assertThatCode(() -> stateMachine.requireTransition(CycleStatus.DRAFT, CycleStatus.HYPOTHESIS_DEFINED, "x"))
            .doesNotThrowAnyException();
        assertThatCode(() -> stateMachine.requireTransition(CycleStatus.HYPOTHESIS_DEFINED, CycleStatus.ACTION_PLANNED, "x"))
            .doesNotThrowAnyException();
        assertThatCode(() -> stateMachine.requireTransition(CycleStatus.ACTION_PLANNED, CycleStatus.RUNNING, "x"))
            .doesNotThrowAnyException();
        assertThatCode(() -> stateMachine.requireTransition(CycleStatus.RUNNING, CycleStatus.DATA_COLLECTION_COMPLETED, "x"))
            .doesNotThrowAnyException();
        assertThatCode(() -> stateMachine.requireTransition(CycleStatus.DATA_COLLECTION_COMPLETED, CycleStatus.ANALYZED, "x"))
            .doesNotThrowAnyException();
        assertThatCode(() -> stateMachine.requireTransition(CycleStatus.ANALYZED, CycleStatus.CLOSED, "x"))
            .doesNotThrowAnyException();
    }

    @Test
    void shouldAllowCancellationFromAllowedStatuses() {
        assertThatCode(() -> stateMachine.requireTransition(CycleStatus.DRAFT, CycleStatus.CANCELLED, "x"))
            .doesNotThrowAnyException();
        assertThatCode(() -> stateMachine.requireTransition(CycleStatus.HYPOTHESIS_DEFINED, CycleStatus.CANCELLED, "x"))
            .doesNotThrowAnyException();
        assertThatCode(() -> stateMachine.requireTransition(CycleStatus.ACTION_PLANNED, CycleStatus.CANCELLED, "x"))
            .doesNotThrowAnyException();
        assertThatCode(() -> stateMachine.requireTransition(CycleStatus.RUNNING, CycleStatus.CANCELLED, "x"))
            .doesNotThrowAnyException();
        assertThatCode(() -> stateMachine.requireTransition(CycleStatus.DATA_COLLECTION_COMPLETED, CycleStatus.CANCELLED, "x"))
            .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectInvalidTransition() {
        assertThatThrownBy(() -> stateMachine.requireTransition(CycleStatus.DRAFT, CycleStatus.RUNNING, "invalid"))
            .isInstanceOf(InvalidStateTransitionException.class)
            .hasMessageContaining("invalid");
    }
}
