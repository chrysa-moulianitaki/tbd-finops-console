SET search_path TO iee2021095;

CREATE OR REPLACE PROCEDURE sp_set_budget(p_team INT, p_month DATE, p_amount NUMERIC)
LANGUAGE plpgsql AS $$
BEGIN
  INSERT INTO budget (team_id, billing_month, amount)
  VALUES (p_team, date_trunc('month', p_month)::date, p_amount)
  ON CONFLICT (team_id, billing_month)
  DO UPDATE SET amount = EXCLUDED.amount, version = budget.version + 1;
END $$;

CREATE OR REPLACE FUNCTION sp_claim_recommendation(p_rec INT, p_user VARCHAR)
RETURNS BOOLEAN LANGUAGE plpgsql AS $$
DECLARE v_status VARCHAR;
BEGIN
  SELECT status INTO v_status FROM recommendation WHERE rec_id = p_rec FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Δεν υπάρχει η σύσταση %', p_rec; END IF;
  IF v_status <> 'open' THEN
    RETURN FALSE;
  END IF;
  UPDATE recommendation
     SET status = 'claimed', claimed_by = p_user, version = version + 1
   WHERE rec_id = p_rec;
  RETURN TRUE;
END $$;

CREATE OR REPLACE FUNCTION fn_team_month_cost(p_team INT, p_month DATE)
RETURNS NUMERIC LANGUAGE sql STABLE AS $$
  SELECT COALESCE(SUM(c.effective_cost), 0)
  FROM cost_line_item c
  JOIN sub_account sa ON sa.sub_account_id = c.sub_account_id
  WHERE sa.team_id = p_team
    AND c.billing_period_start = date_trunc('month', p_month)::date;
$$;

CREATE OR REPLACE FUNCTION fn_cost_by_tag(p_key TEXT, p_month DATE)
RETURNS TABLE (tag_value TEXT, effective_cost NUMERIC) LANGUAGE sql STABLE AS $$
  SELECT COALESCE(c.tags ->> p_key, '(untagged)'), SUM(c.effective_cost)
  FROM cost_line_item c
  WHERE c.billing_period_start = date_trunc('month', p_month)::date
  GROUP BY 1 ORDER BY 2 DESC;
$$;

CREATE OR REPLACE PROCEDURE sp_refresh_cost_views()
LANGUAGE plpgsql AS $$
BEGIN
  REFRESH MATERIALIZED VIEW mv_cost_by_service_month;
  REFRESH MATERIALIZED VIEW mv_cost_by_team_month;
END $$;
