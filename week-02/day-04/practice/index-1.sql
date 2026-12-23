-- One index, on the column that one-filer.sql looks for.
CREATE INDEX return_by_taxpayer ON tax_return (taxpayer_id);
