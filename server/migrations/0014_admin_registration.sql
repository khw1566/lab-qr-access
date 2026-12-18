-- 0014: 온라인 가입을 없애고 관리자가 수기 신청서를 받은 뒤 직접 등록한다.
-- 관리자가 등록할 때마다 "새 가입 신청" 알림(이름·아이디 포함)이 쌓이지 않도록 가입 알림 트리거를 없앤다.
DROP TRIGGER IF EXISTS notify_signup;
-- 더 이상 쓰지 않는 설정 (새 가입 받기, 가입 승인 필요, 학부(과) 목록)
DELETE FROM settings WHERE key IN ('registration_open', 'require_user_approval', 'departments');
