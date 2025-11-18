CREATE TABLE user_data (
id BIGSERIAL PRIMARY KEY,
login VARCHAR UNIQUE,
name VARCHAR NOT NULL,
surname VARCHAR NOT NULL,
password VARCHAR(255),
role VARCHAR(10),
status VARCHAR(10));


CREATE TABLE card (
id BIGSERIAL PRIMARY KEY,
user_data_id BIGINT NOT NULL,
number_card BIGINT NOT NULL,
validity_period VARCHAR,
balance NUMERIC(30, 2) CHECK (balance >= 0),
status varchar NOT NULL,
FOREIGN KEY (user_data_id) REFERENCES user_data(id));

