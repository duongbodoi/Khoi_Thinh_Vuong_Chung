CREATE TABLE users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      VARCHAR(20)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname      VARCHAR(30)  NOT NULL
);

CREATE TABLE maps (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name                 VARCHAR(50) NOT NULL,
    map_level            INT         NOT NULL UNIQUE CHECK (map_level > 0),
    initial_bricks       INT         NOT NULL CHECK (initial_bricks > 0),
    max_bricks           INT         NOT NULL,
    min_duration_seconds INT         CHECK (min_duration_seconds > 0),

    CONSTRAINT chk_maps_bricks CHECK (max_bricks >= initial_bricks)
);

CREATE TABLE game_sessions (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id          BIGINT      NOT NULL REFERENCES users (id),
    map_id           BIGINT      NOT NULL REFERENCES maps (id),
    status           VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS'
                     CHECK (status IN ('IN_PROGRESS', 'WON', 'LOST')),
    score            INT         NOT NULL DEFAULT 0 CHECK (score >= 0),
    started_at       TIMESTAMPTZ NOT NULL,
    finished_at      TIMESTAMPTZ,
    duration_seconds INT         CHECK (duration_seconds >= 0),
    bricks_destroyed INT         CHECK (bricks_destroyed >= 0),
    lives_left       INT         CHECK (lives_left BETWEEN 0 AND 3),

    -- Ván đang chơi thì chưa có kết quả, ván đã xong thì phải có đủ kết quả
    CONSTRAINT chk_game_sessions_result CHECK (
        (status = 'IN_PROGRESS'
            AND finished_at IS NULL
            AND duration_seconds IS NULL
            AND bricks_destroyed IS NULL
            AND lives_left IS NULL)
        OR
        (status IN ('WON', 'LOST')
            AND finished_at IS NOT NULL
            AND duration_seconds IS NOT NULL
            AND bricks_destroyed IS NOT NULL
            AND lives_left IS NOT NULL)
    )
);

-- Lịch sử ván chơi và map đã mở của một người
CREATE INDEX idx_game_sessions_user ON game_sessions (user_id);
-- Bảng xếp hạng của một map
CREATE INDEX idx_game_sessions_map_status ON game_sessions (map_id, status);
