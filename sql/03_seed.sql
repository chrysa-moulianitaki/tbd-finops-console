SET search_path TO iee2021095;

INSERT INTO team (team_name, cost_center, owner_email) VALUES
 ('Platform', 'CC-100', 'platform@example.com'), ('Data', 'CC-200', 'data@example.com'),
 ('Web', 'CC-300', 'web@example.com'), ('ML', 'CC-400', 'ml@example.com');

UPDATE sub_account sa SET team_id = t.team_id
FROM (SELECT sub_account_id, row_number() OVER (ORDER BY sub_account_id) AS rn FROM sub_account) x
JOIN team t ON t.team_id = 1 + (x.rn % 4)
WHERE sa.sub_account_id = x.sub_account_id;

INSERT INTO analysis_run (run_name, status, finished_at) VALUES
 ('test-run-A', 'succeeded', now()), ('test-run-B', 'succeeded', now());
INSERT INTO recommendation (run_id, sub_account_id, service_id, resource_id, rec_type,
                            description, est_monthly_savings)
SELECT 1, x.sub_account_id, x.service_id, x.resource_id, 'rightsize',
       'Δοκιμαστική σύσταση: έλεγχος μεγέθους πόρου (υποθετική εξοικονόμηση 20%)', round(x.cost * 0.2, 2)
FROM (SELECT sub_account_id, service_id, resource_id, SUM(effective_cost) AS cost
      FROM cost_line_item
      WHERE resource_id IS NOT NULL AND sub_account_id IS NOT NULL
      GROUP BY 1, 2, 3 ORDER BY 4 DESC LIMIT 30) x;
