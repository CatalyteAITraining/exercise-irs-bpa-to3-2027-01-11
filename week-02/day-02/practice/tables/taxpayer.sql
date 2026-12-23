CREATE TABLE taxpayer (
    taxpayer_id   integer
        GENERATED ALWAYS AS IDENTITY,
    taxpayer_ref  text,
    full_name     text,
    city          text
);
