CREATE TABLE groceries (
id         BIGSERIAL      PRIMARY KEY,
name       VARCHAR(255)   NOT NULL UNIQUE,                                   -- no duplicate names
category   VARCHAR(100)   NOT NULL,
price      DECIMAL(10,2)  NOT NULL CHECK (price > 0),
unit       VARCHAR(10)    NOT NULL CHECK (unit IN ('KG','G','L','ML','PCS')),
is_active  BOOLEAN        NOT NULL DEFAULT TRUE,                             -- soft delete flag
created_at TIMESTAMPTZ    NOT NULL DEFAULT now(),
updated_at TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uk_groceries_name_lower ON groceries (LOWER(name));    -- "Milk" = "milk"
CREATE INDEX idx_groceries_category ON groceries (category);
