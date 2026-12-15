SELECT id, subject, created_at
FROM ticket
WHERE queue_id = :queue_id
  AND state = 'OPEN'
  AND created_at::date = :'day'::date
ORDER BY created_at DESC, id DESC
LIMIT 20;
