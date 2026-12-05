SET search_path TO iee2021095;

DROP MATERIALIZED VIEW IF EXISTS mv_cost_by_service_month, mv_cost_by_team_month CASCADE;
DROP TABLE IF EXISTS audit_log, recommendation, analysis_run, budget,
  cost_line_item, service, sub_account, billing_account, team, provider CASCADE;
DROP PROCEDURE IF EXISTS sp_set_budget(INT, DATE, NUMERIC), sp_refresh_cost_views();
DROP FUNCTION IF EXISTS sp_claim_recommendation(INT, VARCHAR), fn_team_month_cost(INT, DATE),
  fn_cost_by_tag(TEXT, DATE), trg_audit(), trg_rec_status() CASCADE;
