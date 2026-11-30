-- [기록용] 원본: 홈 서버 ~/docker/monitoring/drafts/user-activity/user_activity.sql (2026-11-30 복사, 내용 변경 없음)
-- 아직 운영 DB에 실행하지 않았다. 이 뷰가 참조하는 public 테이블·컬럼을 바꾸거나 지울 때는 먼저 알리고 뷰도 함께 고친다.
--   account(uid, email, role, leave_yn)
--   journal(account_uid, insert_time), journal_share(account_uid, insert_time), journal_share_comment(account_uid, insert_time)
--   account_bible_write(account_id, insert_time), account_bible_read(account_id, insert_time)
--   account_bible_reading_goal(account_id, insert_time), account_bible_reading_goal_member(account_id, joined_at)
--   prayer_card(author_uid, insert_time), prayer_card_draw(drawer_uid, drawn_at), prayer_card_response(responder_uid, insert_time)
--   reaction(account_uid, insert_time), ministry_member(account_uid, joined_at)

-- 사용자별 활동 조회용 스키마·뷰·읽기 전용 계정 (운영 DB podo)
-- 승인 전에는 실행하지 않는다. 기존 테이블은 바꾸지 않고 추가만 한다.
-- 실행: docker exec -i postgresql psql -U jej -d podo < user_activity.sql
-- 비밀번호는 이 파일에 쓰지 않는다. 실행 후 psql 에서 \password grafana_reader 로 정한다.
\set ON_ERROR_STOP on
BEGIN;

CREATE SCHEMA grafana;

-- 통계에서 뺄 계정(스토어 심사, 테스트). Grafana 계정에는 이 표의 권한을 주지 않는다
CREATE TABLE grafana.excluded_account AS
    SELECT uid, ''::text AS reason FROM public.account WITH NO DATA;

-- 대상 계정: 관리자, 탈퇴, 제외 목록을 뺀다
CREATE VIEW grafana.user_account AS
SELECT a.uid, a.email
  FROM public.account a
 WHERE a.role::text IS DISTINCT FROM 'ADMIN'
   AND a.leave_yn IS DISTINCT FROM 'Y'
   AND NOT EXISTS (SELECT 1 FROM grafana.excluded_account e WHERE e.uid = a.uid);

-- 활동 1건 = 1행. 본문 내용은 담지 않는다.
-- 원본 시각은 KST 로 저장된 timestamp 이므로 timestamptz 로 바꿔 내보낸다
CREATE VIEW grafana.user_activity AS
SELECT u.uid, u.email, x.category, x.activity,
       x.local_time AT TIME ZONE 'Asia/Seoul' AS occurred_at
  FROM (
        SELECT account_uid AS uid, '묵상' AS category, '묵상 작성' AS activity, insert_time AS local_time FROM public.journal
  UNION ALL SELECT account_uid,   '묵상 공유', '묵상 공유',      insert_time FROM public.journal_share
  UNION ALL SELECT account_uid,   '댓글',      '공유 묵상 댓글', insert_time FROM public.journal_share_comment
  UNION ALL SELECT account_id,    '필사',      '필사',           insert_time FROM public.account_bible_write
  UNION ALL SELECT account_id,    '통독',      '통독 기록',      insert_time FROM public.account_bible_read
  UNION ALL SELECT account_id,    '통독',      '통독 목표',      insert_time FROM public.account_bible_reading_goal
  UNION ALL SELECT account_id,    '통독',      '통독 참여',      joined_at   FROM public.account_bible_reading_goal_member
  UNION ALL SELECT author_uid,    '기도',      '기도 쪽지 작성', insert_time FROM public.prayer_card
  UNION ALL SELECT drawer_uid,    '기도',      '기도 쪽지 뽑기', drawn_at    FROM public.prayer_card_draw
  UNION ALL SELECT responder_uid, '기도',      '기도 응답',      insert_time FROM public.prayer_card_response
  UNION ALL SELECT account_uid,   '반응',      '반응',           insert_time FROM public.reaction
  UNION ALL SELECT account_uid,   '모임',      '모임 가입',      joined_at   FROM public.ministry_member
       ) x
  JOIN grafana.user_account u ON u.uid = x.uid;

-- Grafana 전용 계정: 위 두 뷰만 읽는다
CREATE ROLE grafana_reader LOGIN CONNECTION LIMIT 5;
ALTER ROLE grafana_reader SET default_transaction_read_only = on;
ALTER ROLE grafana_reader SET statement_timeout = '10s';
GRANT CONNECT ON DATABASE podo TO grafana_reader;
GRANT USAGE ON SCHEMA grafana TO grafana_reader;
GRANT SELECT ON grafana.user_account, grafana.user_activity TO grafana_reader;

COMMIT;

-- 적용 후 직접 실행할 것
--   제외 계정 등록(심사 계정 이메일, 테스트 uid 는 실제 값으로):
--     INSERT INTO grafana.excluded_account SELECT uid, '심사 계정' FROM public.account WHERE lower(email) = lower('<심사 계정 이메일>');
--     INSERT INTO grafana.excluded_account SELECT uid, '테스트' FROM public.account WHERE uid IN (<uid 목록>);
--   확인:
--     SELECT activity, count(*), max(occurred_at) FROM grafana.user_activity GROUP BY activity ORDER BY 2 DESC;
-- 되돌리기:
--     DROP SCHEMA grafana CASCADE;
--     REVOKE CONNECT ON DATABASE podo FROM grafana_reader;
--     DROP ROLE grafana_reader;
