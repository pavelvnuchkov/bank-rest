CREATE TABLE operation(
id BIGSERIAL PRIMARY KEY,
id_card BIGINT NOT NULL,
status_from_card VARCHAR(10) NOT NULL,
status_to_card VARCHAR(10) NOT NULL,
status_operation VARCHAR(10) NOT NULL,
data_appeals TIMESTAMP,
data_processed TIMESTAMP,
FOREIGN KEY (id_card) REFERENCES card(id) ON DELETE CASCADE)