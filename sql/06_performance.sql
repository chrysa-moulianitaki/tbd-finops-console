SET search_path TO iee2021095;

CREATE INDEX ix_cli_service ON cost_line_item (service_id, billing_period_start);
CREATE INDEX ix_cli_subacct ON cost_line_item (sub_account_id, billing_period_start);
CREATE INDEX ix_cli_tags    ON cost_line_item USING GIN (tags);
CREATE INDEX ix_rec_active  ON recommendation (status) WHERE status IN ('open','claimed');

CREATE MATERIALIZED VIEW mv_cost_by_service_month AS
SELECT c.billing_period_start AS billing_month, sv.service_id, sv.service_name, sv.service_category,
       SUM(c.effective_cost) AS effective_cost, SUM(c.billed_cost) AS billed_cost, COUNT(*) AS line_count
FROM cost_line_item c JOIN service sv ON sv.service_id = c.service_id
GROUP BY 1, 2, 3, 4;
CREATE UNIQUE INDEX ux_mv_service ON mv_cost_by_service_month (billing_month, service_id);

CREATE MATERIALIZED VIEW mv_cost_by_team_month AS
SELECT c.billing_period_start AS billing_month, t.team_id, t.team_name,
       SUM(c.effective_cost) AS effective_cost
FROM cost_line_item c
JOIN sub_account sa ON sa.sub_account_id = c.sub_account_id
JOIN team t         ON t.team_id = sa.team_id
GROUP BY 1, 2, 3;
CREATE UNIQUE INDEX ux_mv_team ON mv_cost_by_team_month (billing_month, team_id);
