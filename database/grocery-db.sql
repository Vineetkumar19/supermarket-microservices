-- grocery-service: own login + own database. Run once as the postgres superuser.
CREATE ROLE grocery_user WITH LOGIN PASSWORD 'grocery_pass';
CREATE DATABASE grocery_db OWNER grocery_user;
REVOKE CONNECT ON DATABASE grocery_db FROM PUBLIC;
