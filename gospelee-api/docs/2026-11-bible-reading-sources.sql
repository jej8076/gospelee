-- 통독표에 포함할 읽기 방법 + 통독 기록의 읽은 방법 (2026-11)
-- 추가만 하는 변경. 기존 통독표는 지금 동작(그냥 읽기 버튼만)과 같게 READ 로 채운다.

ALTER TABLE account_bible_reading_goal
  ADD COLUMN IF NOT EXISTS count_sources VARCHAR(50) NOT NULL DEFAULT 'READ';
COMMENT ON COLUMN account_bible_reading_goal.count_sources IS '통독 집계에 포함할 읽기 방법(쉼표 구분): READ 그냥 읽기, SWIPE 스와이프하여 읽기, WRITE 성경 필사. 통독표 화면의 직접 체크는 항상 허용';

ALTER TABLE account_bible_read
  ADD COLUMN IF NOT EXISTS source VARCHAR(10) NOT NULL DEFAULT 'MANUAL';
COMMENT ON COLUMN account_bible_read.source IS '읽은 방법: MANUAL 통독표 화면 직접 체크, READ 그냥 읽기 버튼, SWIPE 스와이프 자동, WRITE 필사 자동';
