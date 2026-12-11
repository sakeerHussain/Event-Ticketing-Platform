-- Run once as the postgres superuser. Creates the app's login and its two databases.
CREATE ROLE ticketing LOGIN PASSWORD 'ticketing';
CREATE DATABASE ticketing OWNER ticketing;
CREATE DATABASE ticketing_test OWNER ticketing; -- used only by the tests
