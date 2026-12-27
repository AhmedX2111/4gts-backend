INSERT INTO operators (name, organization_key, range_start, range_end)
VALUES
    ('Vodafone', 'vodafone', '01000000000', '01099999999'),
    ('Etisalat', 'etisalat', '01100000000', '01199999999'),
    ('Orange',   'orange',   '01200000000', '01299999999')
ON CONFLICT (organization_key) DO NOTHING;
