-- 크리스마스 기도 쪽지 트리 (포도 전체 기간 설정)
-- 운영 DB 는 ddl-auto none 이므로 배포 전에 직접 실행한다.
CREATE TABLE IF NOT EXISTS prayer_season_event (
    code          VARCHAR(30) PRIMARY KEY,
    enabled       BOOLEAN     NOT NULL DEFAULT FALSE,
    start_at      TIMESTAMP,
    end_at        TIMESTAMP,
    insert_user   VARCHAR(255),
    update_user   VARCHAR(255),
    insert_time   TIMESTAMP,
    update_time   TIMESTAMP
);
COMMENT ON TABLE prayer_season_event IS '포도 전체 기도 쪽지 시즌 연출(크리스마스 등). 운영 관리자만 수정';
COMMENT ON COLUMN prayer_season_event.code IS '시즌 코드 (CHRISTMAS)';
COMMENT ON COLUMN prayer_season_event.start_at IS '시작 시각 (KST)';
COMMENT ON COLUMN prayer_season_event.end_at IS '종료 시각 (KST)';

-- 2026 크리스마스: 12/1 00:00 ~ 12/26 23:59:59 (KST)
INSERT INTO prayer_season_event (code, enabled, start_at, end_at, insert_time, update_time)
VALUES ('CHRISTMAS', TRUE, '2026-12-01 00:00:00', '2026-12-26 23:59:59', NOW(), NOW())
ON CONFLICT (code) DO NOTHING;

-- 기간을 바꿀 때 (예)
-- UPDATE prayer_season_event SET start_at='2026-12-01 00:00:00', end_at='2026-12-26 23:59:59', enabled=TRUE, update_time=NOW() WHERE code='CHRISTMAS';
