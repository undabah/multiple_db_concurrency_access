-- Content tablosu
CREATE TABLE IF NOT EXISTS content (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(255) NOT NULL,
    genre        VARCHAR(100),
    release_date TIMESTAMP
);

-- Users tablosu
CREATE TABLE IF NOT EXISTS users (
    id         BIGSERIAL PRIMARY KEY,
    username   VARCHAR(100) NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE,
    last_login TIMESTAMP
);

-- Watch history tablosu
CREATE TABLE IF NOT EXISTS watch_history (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT REFERENCES users(id),
    content_id  BIGINT REFERENCES content(id),
    watched_at  TIMESTAMP DEFAULT NOW()
);

-- Index'ler
CREATE INDEX IF NOT EXISTS idx_watch_history_user_id    ON watch_history(user_id);
CREATE INDEX IF NOT EXISTS idx_watch_history_content_id ON watch_history(content_id);
CREATE INDEX IF NOT EXISTS idx_content_genre            ON content(genre);
CREATE INDEX IF NOT EXISTS idx_users_last_login         ON users(last_login);
