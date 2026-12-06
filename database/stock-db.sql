-- stock-service: own login + own database. Run once as the postgres superuser.
CREATE ROLE stock_user WITH LOGIN PASSWORD 'stock_pass';
CREATE DATABASE stock_db OWNER stock_user;
REVOKE CONNECT ON DATABASE stock_db FROM PUBLIC;
