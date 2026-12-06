CREATE TABLE stocks (
    id BIGSERIAL PRIMARY KEY,
    grocery_id BIGINT NOT NULL,   -- id from grocery-service (no FK, other DB)
    location VARCHAR(150) NOT NULL,   -- e.g. WAREHOUSE-A
    quantity INT NOT NULL CHECK ( quantity >= 0 ),
    last_updated TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_stocks_grocery_location UNIQUE (grocery_id, location)   -- one row per item per place
);

CREATE INDEX idx_stocks_grocery_id ON stocks (grocery_id);  -- fast "stock for grocery X"