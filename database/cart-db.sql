-- cart-service: own login + own database. Run once as the postgres superuser.
CREATE ROLE cart_user WITH LOGIN PASSWORD 'cart_pass';
CREATE DATABASE cart_db OWNER cart_user;
REVOKE CONNECT ON DATABASE cart_db FROM PUBLIC;
