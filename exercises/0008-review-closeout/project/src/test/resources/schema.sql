CREATE TABLE allocation (
    id BIGINT PRIMARY KEY, tender_id BIGINT NOT NULL,
    invoice_id BIGINT NOT NULL, cents BIGINT NOT NULL
);
