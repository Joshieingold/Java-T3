-- TODO: Step 1 - EXECUTE this script

DROP DATABASE IF EXISTS SpringPizza;
CREATE DATABASE SpringPizza;
USE SpringPizza;

CREATE USER IF NOT EXISTS JavaApp IDENTIFIED BY 'JavaApp';
GRANT ALL ON SpringPizza.* TO JavaApp;
FLUSH privileges;
