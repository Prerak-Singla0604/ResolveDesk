\o /dev/null
-- warm up
SELECT count(*) FROM tickets; SELECT count(*) FROM ticket_comments;
\o
\echo ### search
EXPLAIN (ANALYZE, BUFFERS) SELECT * FROM tickets t WHERE lower(t.title) LIKE '%refund%' ESCAPE '' OR lower(t.description) LIKE '%refund%' ESCAPE '' ORDER BY t.updated_at DESC LIMIT 15;
\echo ### search_count
EXPLAIN (ANALYZE) SELECT count(*) FROM tickets t WHERE lower(t.title) LIKE '%refund%' ESCAPE '' OR lower(t.description) LIKE '%refund%' ESCAPE '';
\echo ### latest
EXPLAIN (ANALYZE) SELECT * FROM tickets ORDER BY updated_at DESC LIMIT 15;
\echo ### customer
EXPLAIN (ANALYZE) SELECT * FROM tickets WHERE created_by_id=500 ORDER BY updated_at DESC LIMIT 15;
\echo ### assigned
EXPLAIN (ANALYZE) SELECT * FROM tickets WHERE assigned_to_id=5 ORDER BY updated_at DESC LIMIT 15;
\echo ### status
EXPLAIN (ANALYZE) SELECT * FROM tickets WHERE status='OPEN' ORDER BY updated_at DESC LIMIT 15;
\echo ### comments
EXPLAIN (ANALYZE) SELECT * FROM ticket_comments WHERE ticket_id=1234 ORDER BY created_at;
