-- 회원 데이터 (Member)
-- 비밀번호는 모두 "password123"으로 BCrypt 암호화됨
INSERT INTO member (student_id, password, name, email, phone, role, deleted, created_at, updated_at) VALUES
('20240001', '$2a$10$8.UnVuG9HHgfqIZXVfUrXu7rJZKlnFI5FvxR8pBvPTsJXJmQh3Hb2', '김철수', 'kim@example.com', '010-1234-5678', 'STUDENT', 0, NOW(), NOW()),
('20240002', '$2a$10$8.UnVuG9HHgfqIZXVfUrXu7rJZKlnFI5FvxR8pBvPTsJXJmQh3Hb2', '이영희', 'lee@example.com', '010-2345-6789', 'STUDENT', 0, NOW(), NOW()),
('20240003', '$2a$10$8.UnVuG9HHgfqIZXVfUrXu7rJZKlnFI5FvxR8pBvPTsJXJmQh3Hb2', '박민수', 'park@example.com', '010-3456-7890', 'STUDENT', 0, NOW(), NOW()),
('20240004', '$2a$10$8.UnVuG9HHgfqIZXVfUrXu7rJZKlnFI5FvxR8pBvPTsJXJmQh3Hb2', '정수진', 'jung@example.com', '010-4567-8901', 'STUDENT', 0, NOW(), NOW()),
('admin001', '$2a$10$8.UnVuG9HHgfqIZXVfUrXu7rJZKlnFI5FvxR8pBvPTsJXJmQh3Hb2', '관리자', 'admin@example.com', '010-9999-0000', 'ADMIN', 0, NOW(), NOW());

-- 장비 데이터 (Equipment)
INSERT INTO equipment (name, category, status, description, image_url, deleted, created_at, updated_at) VALUES
('Canon EOS R5', 'CAMERA', 'AVAILABLE', '4500만 화소 풀프레임 미러리스 카메라', 'https://example.com/canon-r5.jpg', 0, NOW(), NOW()),
('Sony A7 IV', 'CAMERA', 'AVAILABLE', '3300만 화소 풀프레임 미러리스 카메라', 'https://example.com/sony-a7.jpg', 0, NOW(), NOW()),
('Nikon Z6 II', 'CAMERA', 'RENTED', '2450만 화소 풀프레임 미러리스 카메라', 'https://example.com/nikon-z6.jpg', 0, NOW(), NOW()),
('MacBook Pro 16', 'LAPTOP', 'AVAILABLE', 'M3 Max 칩 탑재 16인치 노트북', 'https://example.com/macbook.jpg', 0, NOW(), NOW()),
('Dell XPS 15', 'LAPTOP', 'AVAILABLE', '인텔 i9 프로세서 15.6인치 노트북', 'https://example.com/dell-xps.jpg', 0, NOW(), NOW()),
('Manfrotto 삼각대', 'TRIPOD', 'AVAILABLE', '알루미늄 삼각대 190시리즈', 'https://example.com/manfrotto.jpg', 0, NOW(), NOW()),
('Rode VideoMic Pro', 'AUDIO', 'AVAILABLE', '샷건 마이크 비디오 촬영용', 'https://example.com/rode-mic.jpg', 0, NOW(), NOW()),
('Zoom H6', 'AUDIO', 'RENTED', '핸디 레코더 6채널 오디오 인터페이스', 'https://example.com/zoom-h6.jpg', 0, NOW(), NOW()),
('GoPro Hero 12', 'CAMERA', 'MAINTENANCE', '액션 카메라 방수 기능', 'https://example.com/gopro.jpg', 0, NOW(), NOW()),
('iPad Pro 12.9', 'ETC', 'AVAILABLE', 'M2 칩 탑재 12.9인치 태블릿', 'https://example.com/ipad.jpg', 0, NOW(), NOW());

-- 대여 데이터 (Rental)
-- 현재 대여 중인 건 (RENTED)
INSERT INTO rental (member_id, equipment_id, start_date, end_date, return_date, rental_status, deleted, created_at, updated_at) VALUES
(1, 3, '2025-11-20', '2025-11-30', NULL, 'RENTED', 0, NOW(), NOW()),
(2, 8, '2025-11-22', '2025-11-29', NULL, 'RENTED', 0, NOW(), NOW());

-- 예약된 건 (RESERVED)
INSERT INTO rental (member_id, equipment_id, start_date, end_date, return_date, rental_status, deleted, created_at, updated_at) VALUES
(3, 1, '2025-11-28', '2025-12-05', NULL, 'RESERVED', 0, NOW(), NOW()),
(4, 4, '2025-11-27', '2025-12-03', NULL, 'RESERVED', 0, NOW(), NOW());

-- 반납 완료된 건 (RETURNED - soft deleted)
INSERT INTO rental (member_id, equipment_id, start_date, end_date, return_date, rental_status, deleted, deleted_at, created_at, updated_at) VALUES
(1, 1, '2025-11-10', '2025-11-15', '2025-11-15', 'RETURNED', 1, NOW(), NOW(), NOW()),
(2, 2, '2025-11-05', '2025-11-12', '2025-11-11', 'RETURNED', 1, NOW(), NOW(), NOW());

-- 취소된 건 (soft deleted)
INSERT INTO rental (member_id, equipment_id, start_date, end_date, return_date, rental_status, deleted, deleted_at, created_at, updated_at) VALUES
(3, 5, '2025-11-15', '2025-11-20', NULL, 'RESERVED', 1, NOW(), NOW(), NOW());