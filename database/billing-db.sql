-- billing-service: own login + own database. Run once as the postgres superuser.
CREATE ROLE billing_user WITH LOGIN PASSWORD 'billing_pass';
CREATE DATABASE billing_db OWNER billing_user;
REVOKE CONNECT ON DATABASE billing_db FROM PUBLIC;
