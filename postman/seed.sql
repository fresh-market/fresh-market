-- Postman으로 admin API 테스트하기 전에 필요한 최소 시드 데이터.
-- 실행: docker exec -i mysql mysql -uapp -papp1234 app_db < fm-backend/postman/seed.sql
-- (프로젝트 루트 C:\URECA\fm-infra 에서 실행)

-- 1) 최초 SUPER_ADMIN 계정 (register API를 호출하려면 SUPER_ADMIN이 최소 1명 있어야 함)
--    로그인 비밀번호: test1234 (아래 해시는 이 값에 대한 BCrypt 해시)
INSERT INTO admin (login_id, password_hash, name, role, created_at)
VALUES (
    'superadmin',
    '{bcrypt}$2b$10$DyKb2v/4Lmz2P7LkQKpPOOdDuA23Vtlscq54KXw2JV.jCwztvQZfW',
    '최고관리자',
    'SUPER_ADMIN',
    NOW()
);

-- 2) 회원 등급 (member.grade_id가 FK로 참조함)
INSERT INTO member_grade (name, discount_rate, promotion_rule)
VALUES ('기본', 0.00, NULL);

INSERT INTO member_grade (name, discount_rate, promotion_rule)
VALUES ('단골', 5.00, '누적 구매 50만원 이상');

-- 3) 테스트용 회원 (차단/차단해제/등급변경 테스트 대상, grade_id=1 = '기본' 등급)
INSERT INTO member (email, password_hash, name, nickname, phone, grade_id, marketing_agreed, status, created_at)
VALUES (
    'test@example.com',
    '{bcrypt}$2b$10$DyKb2v/4Lmz2P7LkQKpPOOdDuA23Vtlscq54KXw2JV.jCwztvQZfW',
    '테스트유저',
    '테스트닉네임',
    '01012345678',
    1,
    0,
    'ACTIVE',
    NOW()
);
