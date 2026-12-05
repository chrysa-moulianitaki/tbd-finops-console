SET search_path TO iee2021095;

DO $$
DECLARE m DATE;
BEGIN
  FOR m IN SELECT DISTINCT left(billing_period_start, 10)::date FROM stg_focus ORDER BY 1 LOOP
    EXECUTE format('CREATE TABLE IF NOT EXISTS cost_line_item_%s PARTITION OF cost_line_item
                    FOR VALUES FROM (%L) TO (%L)',
                   to_char(m, 'YYYY_MM'), m, (m + INTERVAL '1 month')::date);
  END LOOP;
END $$;

INSERT INTO provider (provider_name)
SELECT DISTINCT provider_name FROM stg_focus WHERE provider_name IS NOT NULL
ON CONFLICT DO NOTHING;

INSERT INTO billing_account (billing_account_id, billing_account_name, provider_id)
SELECT DISTINCT ON (s.billing_account_id) s.billing_account_id, s.billing_account_name, p.provider_id
FROM stg_focus s JOIN provider p ON p.provider_name = s.provider_name
ORDER BY s.billing_account_id
ON CONFLICT DO NOTHING;

INSERT INTO sub_account (sub_account_id, sub_account_name, billing_account_id)
SELECT DISTINCT ON (sub_account_id) sub_account_id, sub_account_name, billing_account_id
FROM stg_focus WHERE sub_account_id IS NOT NULL
ORDER BY sub_account_id
ON CONFLICT DO NOTHING;

INSERT INTO service (provider_id, service_name, service_category)
SELECT DISTINCT ON (p.provider_id, s.service_name) p.provider_id, s.service_name, s.service_category
FROM stg_focus s JOIN provider p ON p.provider_name = s.provider_name
WHERE s.service_name IS NOT NULL
ORDER BY p.provider_id, s.service_name
ON CONFLICT DO NOTHING;

INSERT INTO cost_line_item (billing_period_start, charge_period_start, charge_period_end,
       sub_account_id, service_id, region_id, resource_id, charge_category,
       billed_cost, effective_cost, list_cost, consumed_quantity, consumed_unit,
       billing_currency, tags)
SELECT left(s.billing_period_start, 10)::date,
       s.charge_period_start::timestamptz, s.charge_period_end::timestamptz,
       s.sub_account_id, sv.service_id, NULLIF(s.region_id, ''), NULLIF(s.resource_id, ''),
       initcap(s.charge_category),
       s.billed_cost::numeric, s.effective_cost::numeric, NULLIF(s.list_cost, '')::numeric,
       NULLIF(s.consumed_quantity, '')::numeric, NULLIF(s.consumed_unit, ''),
       COALESCE(NULLIF(s.billing_currency, ''), 'USD'), NULLIF(s.tags, '')::jsonb
FROM stg_focus s
JOIN provider p      ON p.provider_name = s.provider_name
LEFT JOIN service sv ON sv.provider_id = p.provider_id AND sv.service_name = s.service_name;

ANALYZE cost_line_item;
