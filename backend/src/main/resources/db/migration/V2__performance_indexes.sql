-- Trigram indexes let PostgreSQL use an index for LIKE '%text%' searches.
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX idx_ticket_title_trgm ON tickets USING gin (lower(title) gin_trgm_ops);
CREATE INDEX idx_ticket_description_trgm ON tickets USING gin (lower(description) gin_trgm_ops);

-- The ticket list is sorted by last update, newest first.
CREATE INDEX idx_ticket_updated_at ON tickets (updated_at DESC);

-- Filter plus sort in one index. These replace the single-column indexes from V1.
CREATE INDEX idx_ticket_created_by_updated ON tickets (created_by_id, updated_at DESC);
CREATE INDEX idx_ticket_assigned_to_updated ON tickets (assigned_to_id, updated_at DESC);
CREATE INDEX idx_ticket_status_updated ON tickets (status, updated_at DESC);
DROP INDEX idx_ticket_created_by;
DROP INDEX idx_ticket_assigned_to;
DROP INDEX idx_ticket_status;

-- PostgreSQL does not index foreign keys automatically.
CREATE INDEX idx_comment_ticket_created ON ticket_comments (ticket_id, created_at);
