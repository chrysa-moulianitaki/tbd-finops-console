SET search_path TO iee2021095;

CREATE OR REPLACE FUNCTION trg_audit() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  INSERT INTO audit_log (table_name, operation, app_user, row_pk, old_row, new_row)
  VALUES (TG_TABLE_NAME, left(TG_OP, 1),
          current_setting('app.user', true),
          CASE WHEN TG_OP = 'DELETE' THEN to_jsonb(OLD) ->> TG_ARGV[0]
               ELSE to_jsonb(NEW) ->> TG_ARGV[0] END,
          CASE WHEN TG_OP <> 'INSERT' THEN to_jsonb(OLD) END,
          CASE WHEN TG_OP <> 'DELETE' THEN to_jsonb(NEW) END);
  RETURN NULL;
END $$;

CREATE TRIGGER audit_team    AFTER INSERT OR UPDATE OR DELETE ON team
  FOR EACH ROW EXECUTE FUNCTION trg_audit('team_id');
CREATE TRIGGER audit_budget  AFTER INSERT OR UPDATE OR DELETE ON budget
  FOR EACH ROW EXECUTE FUNCTION trg_audit('budget_id');
CREATE TRIGGER audit_subacct AFTER INSERT OR UPDATE OR DELETE ON sub_account
  FOR EACH ROW EXECUTE FUNCTION trg_audit('sub_account_id');
CREATE TRIGGER audit_run     AFTER INSERT OR UPDATE OR DELETE ON analysis_run
  FOR EACH ROW EXECUTE FUNCTION trg_audit('run_id');
CREATE TRIGGER audit_rec     AFTER INSERT OR UPDATE OR DELETE ON recommendation
  FOR EACH ROW EXECUTE FUNCTION trg_audit('rec_id');

CREATE OR REPLACE FUNCTION trg_rec_status() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  IF OLD.status = 'implemented' AND NEW.status <> 'implemented' THEN
    RAISE EXCEPTION 'Η σύσταση % έχει ήδη υλοποιηθεί', OLD.rec_id;
  END IF;
  IF NEW.status = 'open' THEN
    NEW.claimed_by := NULL;  NEW.claimed_at := NULL;
  ELSIF OLD.status = 'open' THEN
    NEW.claimed_at := now();
  END IF;
  RETURN NEW;
END $$;

CREATE TRIGGER rec_status BEFORE UPDATE OF status ON recommendation
  FOR EACH ROW EXECUTE FUNCTION trg_rec_status();
