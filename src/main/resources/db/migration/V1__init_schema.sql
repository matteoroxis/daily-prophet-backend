-- ============================================================
-- V1 — Daily Prophet: schema iniziale
-- ============================================================

-- Feed sources (fonti RSS/Atom)
CREATE TABLE feed_source (
    id                     BIGSERIAL PRIMARY KEY,
    name                   VARCHAR(255) NOT NULL,
    url                    TEXT NOT NULL UNIQUE,
    site_type              VARCHAR(80)  NOT NULL DEFAULT 'RSS',
    language               VARCHAR(16),
    trust_score            NUMERIC(5,2) DEFAULT 0.5,
    active                 BOOLEAN      NOT NULL DEFAULT TRUE,
    poll_frequency_minutes INT          NOT NULL DEFAULT 60,
    created_at             TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at             TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Articoli ingestati
CREATE TABLE article (
    id                  BIGSERIAL PRIMARY KEY,
    source_id           BIGINT       NOT NULL REFERENCES feed_source(id),
    guid                VARCHAR(512),
    article_url         TEXT         NOT NULL,
    title               TEXT         NOT NULL,
    summary             TEXT,
    content_raw         TEXT,
    language            VARCHAR(16),
    published_at        TIMESTAMP,
    fetched_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    hash_signature      VARCHAR(128),
    canonical_event_key VARCHAR(255),
    importance_score    NUMERIC(8,4),
    UNIQUE (source_id, article_url)
);

CREATE INDEX idx_article_source_id      ON article(source_id);
CREATE INDEX idx_article_published_at   ON article(published_at DESC);
CREATE INDEX idx_article_hash_signature ON article(hash_signature);

-- Profilo utente (singolo utente per Fase 1 — id=1 via seed)
CREATE TABLE user_profile (
    id                  BIGSERIAL    PRIMARY KEY,
    username            VARCHAR(255) NOT NULL UNIQUE,
    digest_language     VARCHAR(16)  NOT NULL DEFAULT 'it',
    summary_style       VARCHAR(50)  NOT NULL DEFAULT 'executive',
    default_digest_time VARCHAR(10)           DEFAULT '07:00',
    active              BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Interessi utente (topic con peso)
CREATE TABLE user_interest (
    id         BIGSERIAL    PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES user_profile(id) ON DELETE CASCADE,
    topic_name VARCHAR(120) NOT NULL,
    weight     NUMERIC(6,3) NOT NULL DEFAULT 1.0,
    UNIQUE (user_id, topic_name)
);

-- Preferenze utente per fonte (peso e flag esclusione)
CREATE TABLE user_source_preference (
    id       BIGSERIAL    PRIMARY KEY,
    user_id  BIGINT       NOT NULL REFERENCES user_profile(id) ON DELETE CASCADE,
    source_id BIGINT      NOT NULL REFERENCES feed_source(id)  ON DELETE CASCADE,
    weight   NUMERIC(6,3) NOT NULL DEFAULT 1.0,
    excluded BOOLEAN      NOT NULL DEFAULT FALSE,
    UNIQUE (user_id, source_id)
);

-- Digest giornaliero
CREATE TABLE daily_digest (
    id               BIGSERIAL    PRIMARY KEY,
    user_id          BIGINT       NOT NULL REFERENCES user_profile(id),
    digest_date      DATE         NOT NULL,
    title            VARCHAR(255) NOT NULL,
    content_markdown TEXT         NOT NULL,
    content_html     TEXT,
    status           VARCHAR(50)  NOT NULL DEFAULT 'DRAFT',
    created_at       TIMESTAMP    NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, digest_date)
);

CREATE INDEX idx_daily_digest_user_date ON daily_digest(user_id, digest_date DESC);

-- Articoli inclusi nel digest con posizione di ranking
CREATE TABLE digest_article (
    id            BIGSERIAL PRIMARY KEY,
    digest_id     BIGINT NOT NULL REFERENCES daily_digest(id) ON DELETE CASCADE,
    article_id    BIGINT NOT NULL REFERENCES article(id),
    rank_position INT    NOT NULL,
    rationale     TEXT,
    UNIQUE (digest_id, article_id)
);
