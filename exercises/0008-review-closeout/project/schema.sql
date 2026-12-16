-- MySQL 8.4 production schema. All DATETIME values are UTC.
CREATE TABLE tender (
    id BIGINT PRIMARY KEY, shop BIGINT NOT NULL, posted DATETIME(6) NOT NULL,
    cents BIGINT NOT NULL, method VARCHAR(16) NOT NULL, settled BOOLEAN NOT NULL,
    INDEX shop_time (shop, posted)
);
CREATE TABLE allocation (
    id BIGINT PRIMARY KEY, tender_id BIGINT NOT NULL, invoice_id BIGINT NOT NULL,
    cents BIGINT NOT NULL, INDEX by_tender (tender_id),
    FOREIGN KEY (tender_id) REFERENCES tender(id)
);
