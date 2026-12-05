SET search_path TO iee2021095;

CREATE TABLE provider (
  provider_id   SERIAL PRIMARY KEY,
  provider_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE team (
  team_id     SERIAL PRIMARY KEY,
  team_name   VARCHAR(80)  NOT NULL UNIQUE,
  cost_center VARCHAR(20)  NOT NULL,
  owner_email VARCHAR(120) NOT NULL CHECK (owner_email LIKE '%_@_%')
);

CREATE TABLE billing_account (
  billing_account_id   VARCHAR(100) PRIMARY KEY,
  billing_account_name VARCHAR(200),
  provider_id          INT NOT NULL REFERENCES provider
);

CREATE TABLE sub_account (
  sub_account_id     VARCHAR(200) PRIMARY KEY,
  sub_account_name   VARCHAR(200),
  billing_account_id VARCHAR(100) NOT NULL REFERENCES billing_account,
  team_id            INT REFERENCES team ON DELETE SET NULL
);

CREATE TABLE service (
  service_id       SERIAL PRIMARY KEY,
  provider_id      INT NOT NULL REFERENCES provider,
  service_name     VARCHAR(200) NOT NULL,
  service_category VARCHAR(50),
  UNIQUE (provider_id, service_name)
);

CREATE TABLE cost_line_item (
  line_id              BIGSERIAL,
  billing_period_start DATE         NOT NULL,
  charge_period_start  TIMESTAMPTZ  NOT NULL,
  charge_period_end    TIMESTAMPTZ  NOT NULL,
  sub_account_id       VARCHAR(200) REFERENCES sub_account,
  service_id           INT          REFERENCES service,
  region_id            VARCHAR(50),
  resource_id          VARCHAR(500),
  charge_category      VARCHAR(20)  NOT NULL
        CHECK (charge_category IN ('Usage','Purchase','Tax','Credit','Adjustment')),
  billed_cost          NUMERIC(20,10) NOT NULL,
  effective_cost       NUMERIC(20,10) NOT NULL,
  list_cost            NUMERIC(20,10),
  consumed_quantity    NUMERIC(24,10),
  consumed_unit        VARCHAR(50),
  billing_currency     CHAR(3)      NOT NULL,
  tags                 JSONB,
  PRIMARY KEY (line_id, billing_period_start),
  CHECK (charge_period_end >= charge_period_start)
) PARTITION BY RANGE (billing_period_start);

CREATE TABLE cost_line_item_default PARTITION OF cost_line_item DEFAULT;

CREATE TABLE budget (
  budget_id     SERIAL PRIMARY KEY,
  team_id       INT NOT NULL REFERENCES team ON DELETE CASCADE,
  billing_month DATE NOT NULL CHECK (billing_month = date_trunc('month', billing_month)::date),
  amount        NUMERIC(14,2) NOT NULL CHECK (amount >= 0),
  version       INT NOT NULL DEFAULT 0,
  UNIQUE (team_id, billing_month)
);

CREATE TABLE analysis_run (
  run_id            SERIAL PRIMARY KEY,
  started_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
  finished_at       TIMESTAMPTZ,
  run_name          VARCHAR(50) NOT NULL,
  scope_sub_account VARCHAR(200) REFERENCES sub_account,
  status            VARCHAR(12) NOT NULL DEFAULT 'running'
                    CHECK (status IN ('running','succeeded','failed')),
  CHECK (finished_at IS NULL OR finished_at >= started_at)
);

CREATE TABLE recommendation (
  rec_id              SERIAL PRIMARY KEY,
  run_id              INT NOT NULL REFERENCES analysis_run ON DELETE CASCADE,
  sub_account_id      VARCHAR(200) NOT NULL REFERENCES sub_account,
  service_id          INT REFERENCES service,
  resource_id         VARCHAR(500),
  rec_type            VARCHAR(20) NOT NULL
                      CHECK (rec_type IN ('rightsize','idle','commitment','storage-tier','other')),
  description         TEXT NOT NULL,
  est_monthly_savings NUMERIC(12,2) NOT NULL CHECK (est_monthly_savings >= 0),
  status              VARCHAR(12) NOT NULL DEFAULT 'open'
                      CHECK (status IN ('open','claimed','approved','rejected','implemented')),
  claimed_by          VARCHAR(60),
  claimed_at          TIMESTAMPTZ,
  version             INT NOT NULL DEFAULT 0,
  CHECK ((status = 'open') = (claimed_by IS NULL))
);

CREATE TABLE audit_log (
  log_id     BIGSERIAL PRIMARY KEY,
  table_name VARCHAR(40) NOT NULL,
  operation  CHAR(1)     NOT NULL CHECK (operation IN ('I','U','D')),
  changed_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  db_user    VARCHAR(60) NOT NULL DEFAULT current_user,
  app_user   VARCHAR(60),
  row_pk     TEXT,
  old_row    JSONB,
  new_row    JSONB
);
