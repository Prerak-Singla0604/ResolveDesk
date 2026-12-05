SELECT setseed(0.42);
INSERT INTO users(full_name,email,password_hash,role,active,created_at)
SELECT 'User '||g, 'u'||g||'@x.test','x', CASE WHEN g<=20 THEN 'AGENT' ELSE 'CUSTOMER' END, true, now() FROM generate_series(1,2000) g;
INSERT INTO tickets(title,description,status,priority,category,created_by_id,assigned_to_id,created_at,updated_at)
SELECT 'Issue '||g||' '||(ARRAY['login','billing','dashboard','export','email'])[1+floor(random()*5)::int],
 'Customer report '||md5(g::text)||' '||md5((g*7)::text)||CASE WHEN g%1000=0 THEN ' refund needed' ELSE '' END,
 (ARRAY['OPEN','IN_PROGRESS','RESOLVED','CLOSED'])[1+floor(random()*4)::int],
 (ARRAY['LOW','MEDIUM','HIGH','URGENT'])[1+floor(random()*4)::int],
 'GENERAL', 21+floor(random()*1980)::int, 1+floor(random()*20)::int, now(), now()-random()*interval '365 days'
FROM generate_series(1,200000) g;
INSERT INTO ticket_comments(ticket_id,author_id,body,internal,ai_assisted,created_at)
SELECT 1+floor(random()*200000)::int, 1+floor(random()*2000)::int, 'comment '||g, false,false, now()-random()*interval '300 days' FROM generate_series(1,500000) g;
ANALYZE;
