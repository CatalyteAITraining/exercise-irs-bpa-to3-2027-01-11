-- One index on two columns, in place of the last one.
DROP INDEX IF EXISTS return_by_taxpayer;
CREATE INDEX return_by_taxpayer_and_day ON tax_return (taxpayer_id, filed_on);
