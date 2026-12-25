-- A case above 500,000.00 goes to the large-case team.
ALTER TABLE tax_case ADD CONSTRAINT tax_case_balance_due_within_limits CHECK (balance_due BETWEEN 0 AND 500000);
