CREATE INDEX taxpayer_by_lower_name ON taxpayer (lower(full_name));
ANALYZE taxpayer;
