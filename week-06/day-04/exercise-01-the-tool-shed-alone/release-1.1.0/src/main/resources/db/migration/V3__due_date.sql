-- Every loan has a due date: 14 days after the lending day.
ALTER TABLE loan ADD COLUMN due_on DATE;
-- Next: give every loan that is saved already its own due date, worked out from the day it was lent.
-- Last: make the database refuse a loan that has no due date.
