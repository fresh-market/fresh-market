-- 신규 회원가입(F1) 시 부여할 기본 등급 시드
INSERT INTO member_grade (name, discount_rate, promotion_rule, is_default) VALUES
('기본', 0.00, NULL, TRUE);
