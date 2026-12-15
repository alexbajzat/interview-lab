CREATE TABLE ticket (
    id bigint PRIMARY KEY,
    queue_id bigint NOT NULL,
    state text NOT NULL,
    created_at timestamp NOT NULL,
    subject text NOT NULL,
    body text NOT NULL
);

-- Queue 7 handles most of the traffic. Times are UTC, at minute precision.
INSERT INTO ticket
SELECT n, CASE WHEN n % 5 < 3 THEN 7 ELSE 50 + n % 31 END,
       CASE WHEN n % 7 < 2 THEN 'OPEN' ELSE 'CLOSED' END,
       timestamp '2026-10-01' + ((n - 1) / 4) * interval '1 minute',
       'Case ' || n, repeat(md5(n::text), 6)
FROM generate_series(1, 288000) AS g(n);

INSERT INTO ticket VALUES
    (300001, 99, 'OPEN', '2026-10-17 00:00', 'First', ''),
    (300002, 99, 'OPEN', '2026-10-17 23:59:59.999999', 'Last', ''),
    (300003, 99, 'OPEN', '2026-10-18 00:00', 'Tomorrow', ''),
    (300004, 99, 'CLOSED', '2026-10-17 14:00', 'Closed', '');

CREATE INDEX ticket_queue_idx ON ticket (queue_id);
CREATE INDEX ticket_created_idx ON ticket (created_at);
ANALYZE ticket;
