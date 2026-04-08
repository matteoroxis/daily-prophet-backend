-- ============================================================
-- V3 — Daily Prophet: Agent Runtime schema (Fase 2)
-- ============================================================

-- Goal sottomesso dall'utente o dallo scheduler
CREATE TABLE agent_goal (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT       NOT NULL REFERENCES user_profile(id),
    goal_type    VARCHAR(80)  NOT NULL DEFAULT 'MORNING_DIGEST',
    goal_payload JSONB        NOT NULL DEFAULT '{}',
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Singola esecuzione agentica per un goal
CREATE TABLE agent_run (
    id                 BIGSERIAL PRIMARY KEY,
    goal_id            BIGINT      NOT NULL REFERENCES agent_goal(id),
    state              VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    iteration_count    INT         NOT NULL DEFAULT 0,
    tool_call_count    INT         NOT NULL DEFAULT 0,
    token_usage_total  INT                  DEFAULT 0,
    started_at         TIMESTAMP   NOT NULL DEFAULT NOW(),
    completed_at       TIMESTAMP,
    failure_reason     TEXT
);

CREATE INDEX idx_agent_run_goal_id ON agent_run(goal_id);
CREATE INDEX idx_agent_run_state   ON agent_run(state);

-- Step del piano generato dal Planner
CREATE TABLE plan_step (
    id               BIGSERIAL   PRIMARY KEY,
    run_id           BIGINT      NOT NULL REFERENCES agent_run(id) ON DELETE CASCADE,
    step_order       INT         NOT NULL,
    step_id          VARCHAR(64) NOT NULL,
    action           VARCHAR(120) NOT NULL,
    tool_name        VARCHAR(120),
    status           VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    input_payload    JSONB,
    output_payload   JSONB,
    success_criteria TEXT
);

CREATE INDEX idx_plan_step_run_id ON plan_step(run_id, step_order);

-- Singola invocazione di tool durante una run
CREATE TABLE tool_execution (
    id             BIGSERIAL   PRIMARY KEY,
    run_id         BIGINT      NOT NULL REFERENCES agent_run(id) ON DELETE CASCADE,
    step_id        BIGINT               REFERENCES plan_step(id),
    tool_name      VARCHAR(120) NOT NULL,
    status         VARCHAR(50)  NOT NULL DEFAULT 'RUNNING',
    started_at     TIMESTAMP    NOT NULL DEFAULT NOW(),
    completed_at   TIMESTAMP,
    input_payload  JSONB,
    output_payload JSONB,
    error_payload  JSONB,
    cost_tokens    INT,
    elapsed_ms     BIGINT
);

CREATE INDEX idx_tool_execution_run_id ON tool_execution(run_id);

-- Esito della valutazione del Judge per ogni iterazione
CREATE TABLE judge_evaluation (
    id                   BIGSERIAL   PRIMARY KEY,
    run_id               BIGINT      NOT NULL REFERENCES agent_run(id) ON DELETE CASCADE,
    iteration_no         INT         NOT NULL,
    verdict              VARCHAR(50) NOT NULL,
    score                NUMERIC(6,4),
    issues               JSONB,
    recommended_actions  JSONB,
    created_at           TIMESTAMP   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_judge_evaluation_run_id ON judge_evaluation(run_id);

-- Aggancio del digest alla run che lo ha generato
ALTER TABLE daily_digest ADD COLUMN run_id BIGINT REFERENCES agent_run(id);
