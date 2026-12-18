-- 이미 서버(D1)에 올라가 있는 개인정보를 지운다. 되돌릴 수 없으므로 필요한 내용을 먼저 종이·오프라인으로 옮긴 뒤 실행한다.
-- 실행: npx wrangler d1 execute lab-access --remote --file=scripts/purge-online-personal-data.sql
-- 지우는 것: 이용 신청서의 연락처·학부(과)·지도교수 성명·서명 이미지, 계정의 연락처·학부(과),
--           가입 반려 보관 기록(학번·비밀번호 해시), 이름·학번이 들어간 "새 가입 신청" 알림.
-- 남기는 것: 아이디, 이름(화면 표시용), 이용 신청·승인 내역, 출입 기록.
UPDATE reservations SET phone = NULL, department = NULL, advisor_name = NULL, advisor_sig = NULL
  WHERE phone IS NOT NULL OR department IS NOT NULL OR advisor_name IS NOT NULL OR advisor_sig IS NOT NULL;
UPDATE users SET phone = NULL, department = NULL WHERE phone IS NOT NULL OR department IS NOT NULL;
DELETE FROM signup_rejections;
DELETE FROM notifications WHERE user_id IS NULL AND title = '새 가입 신청';
