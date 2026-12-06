CREATE TABLE cart_items (

    id BIGSERIAL PRIMARY KEY ,
    grocery_id BIGINT NOT NULL UNIQUE,    -- same item twice -> increase quantity, not new row
    grocery_name VARCHAR(255) NOT NULL,   -- copied from grocery-service
    quantity INT NOT NULL CHECK ( quantity > 0 ),
    unit_price DECIMAL(10,2) NOT NULL CHECK ( unit_price > 0 ) ,
    total_price DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_cart_items_total CHECK(total_price = quantity*unit_price)

);