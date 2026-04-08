-- ============================================================
-- V2 — Seed: utente di default (hardcoded per Fase 1)
-- ============================================================
INSERT INTO user_profile (id, username, digest_language, summary_style, default_digest_time, active)
VALUES (1, 'default', 'it', 'executive', '07:00', TRUE)
ON CONFLICT (id) DO NOTHING;

-- Resetta la sequenza per evitare conflitti con id=1 già occupato
SELECT setval('user_profile_id_seq', (SELECT MAX(id) FROM user_profile));
