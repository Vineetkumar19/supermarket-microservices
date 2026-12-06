-- one row per bill (the bill header)
CREATE TABLE billing_history(

    id BIGSERIAL PRIMARY KEY,  -- shown as "BILL-" + id
    total_items INT NOT NULL CHECK ( total_items > 0 ),
    total_amount DECIMAL(10,2) NOT NULL CHECK ( total_amount > 0 ),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- one row per item inside a bill (the bill lines)
CREATE TABLE billing_history_items (

    id BIGSERIAL PRIMARY KEY,
    billing_history_id  BIGINT NOT NULL,
    grocery_id BIGINT NOT NULL,
    grocery_name VARCHAR(255) NOT NULL,   -- snapshot at bill time
    quantity INT NOT NULL CHECK ( quantity > 0 ),
    unit_price DECIMAL(10,2) NOT NULL CHECK ( unit_price > 0 ),   -- snapshot at bill time
    total_price DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_billing_items_total CHECK (total_price = quantity*unit_price),
    CONSTRAINT fk_billing_items_history FOREIGN KEY (billing_history_id) REFERENCES billing_history (id) ON DELETE CASCADE

);

-- fast "items of bill X"
CREATE INDEX idx_billing_items_history_id
    ON billing_history_items (billing_history_id);