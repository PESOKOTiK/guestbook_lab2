-- Lab 9: Spring Security columns (email, enabled, confirmation_code) and BCrypt password hashes
ALTER TABLE users ADD COLUMN email VARCHAR(255);
ALTER TABLE users ADD COLUMN enabled BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE users ADD COLUMN confirmation_code VARCHAR(100);

-- Seeded credentials (BCrypt strength 10):
--   pesokotik     / admin123 (ROLE_ADMIN)
--   evgenia       / user123  (ROLE_USER)
--   student_sumdu / user123  (ROLE_USER)
UPDATE users SET email = 'admin@sumdu.edu.ua', enabled = TRUE, password = '$2a$10$0fPwd/2r8v24yx9likmEj.EvJggouSK2YKfF2KvbCGwcJtp.pm1O.' WHERE username = 'pesokotik';
UPDATE users SET email = 'evgenia@sumdu.edu.ua', enabled = TRUE, password = '$2a$10$r2uyL/4k3TOq0JFsSKGqt.aiWdWeRoK8NFyyDCDLwz.8kWhCv4nc6' WHERE username = 'evgenia';
UPDATE users SET email = 'student@sumdu.edu.ua', enabled = TRUE, password = '$2a$10$r2uyL/4k3TOq0JFsSKGqt.aiWdWeRoK8NFyyDCDLwz.8kWhCv4nc6' WHERE username = 'student_sumdu';
