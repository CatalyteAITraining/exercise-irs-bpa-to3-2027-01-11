-- The desk's orders for office supplies. The desk and its orders are made up.
CREATE TABLE supply_order (
    order_id    integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    item        text           NOT NULL,
    amount      numeric(10, 2) NOT NULL,
    ordered_by  text           NOT NULL,
    status      text           NOT NULL DEFAULT 'new' CHECK (status IN ('new', 'signed'))
);

INSERT INTO supply_order (item, amount, ordered_by, status) VALUES
    ('desk lamp',        24.90, 'robin', 'new'),
    ('printer paper',    50.00, 'robin', 'new'),
    ('office chair',    189.00, 'dana',  'new'),
    ('paper clips',       3.75, 'robin', 'new'),
    ('back support',     64.50, 'dana',  'new');
