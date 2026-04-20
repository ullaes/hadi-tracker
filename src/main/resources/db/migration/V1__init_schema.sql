CREATE TABLE experiment_cycle (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(64) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    started_at TIMESTAMPTZ,
    data_collection_completed_at TIMESTAMPTZ,
    analyzed_at TIMESTAMPTZ,
    closed_at TIMESTAMPTZ,
    cancelled_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_experiment_cycle_status ON experiment_cycle (status);

CREATE TABLE hypothesis (
    id UUID PRIMARY KEY,
    cycle_id UUID NOT NULL UNIQUE,
    statement TEXT NOT NULL,
    expected_outcome TEXT,
    metric_name VARCHAR(255) NOT NULL,
    metric_unit VARCHAR(64),
    baseline_value NUMERIC(19, 4) NOT NULL,
    target_threshold NUMERIC(19, 4) NOT NULL,
    comparison_operator VARCHAR(64) NOT NULL,
    minimum_observations INTEGER NOT NULL CHECK (minimum_observations > 0),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_hypothesis_cycle FOREIGN KEY (cycle_id) REFERENCES experiment_cycle (id) ON DELETE CASCADE
);

CREATE TABLE action_plan (
    id UUID PRIMARY KEY,
    cycle_id UUID NOT NULL UNIQUE,
    action_description TEXT NOT NULL,
    frequency_description TEXT NOT NULL,
    planned_duration_days INTEGER NOT NULL CHECK (planned_duration_days > 0),
    compliance_threshold_percent NUMERIC(5, 2) NOT NULL CHECK (compliance_threshold_percent >= 0 AND compliance_threshold_percent <= 100),
    critical_failure_rule TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_action_plan_cycle FOREIGN KEY (cycle_id) REFERENCES experiment_cycle (id) ON DELETE CASCADE
);

CREATE TABLE observation (
    id UUID PRIMARY KEY,
    cycle_id UUID NOT NULL,
    observation_date DATE NOT NULL,
    action_performed BOOLEAN NOT NULL,
    metric_value NUMERIC(19, 4) NOT NULL,
    note TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_observation_cycle FOREIGN KEY (cycle_id) REFERENCES experiment_cycle (id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX uk_observation_cycle_date ON observation (cycle_id, observation_date);
CREATE INDEX idx_observation_cycle_id ON observation (cycle_id);

CREATE TABLE analysis_result (
    id UUID PRIMARY KEY,
    cycle_id UUID NOT NULL UNIQUE,
    observations_count INTEGER NOT NULL,
    compliance_rate_percent NUMERIC(5, 2) NOT NULL,
    baseline_value NUMERIC(19, 4) NOT NULL,
    actual_average_value NUMERIC(19, 4) NOT NULL,
    delta_value NUMERIC(19, 4) NOT NULL,
    verdict VARCHAR(64) NOT NULL,
    reasoning TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_analysis_result_cycle FOREIGN KEY (cycle_id) REFERENCES experiment_cycle (id) ON DELETE CASCADE
);

CREATE TABLE cycle_event (
    id UUID PRIMARY KEY,
    cycle_id UUID NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    payload_json TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_cycle_event_cycle FOREIGN KEY (cycle_id) REFERENCES experiment_cycle (id) ON DELETE CASCADE
);

CREATE INDEX idx_cycle_event_cycle_id_created_at ON cycle_event (cycle_id, created_at);
