-- 导入高二男生宿舍学生数据
-- 从 Excel 文件提取的27名学生
-- 生成时间: 2026-01-22

-- ==================== 宿舍数据 ====================
-- 每间宿舍6人，共5间宿舍

INSERT INTO dormitory (dorm_number, floor, capacity, building, created_at, updated_at) VALUES ('3001', 3, 6, '男生宿舍楼', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO dormitory (dorm_number, floor, capacity, building, created_at, updated_at) VALUES ('3002', 3, 6, '男生宿舍楼', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO dormitory (dorm_number, floor, capacity, building, created_at, updated_at) VALUES ('3003', 3, 6, '男生宿舍楼', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO dormitory (dorm_number, floor, capacity, building, created_at, updated_at) VALUES ('3004', 3, 6, '男生宿舍楼', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO dormitory (dorm_number, floor, capacity, building, created_at, updated_at) VALUES ('3005', 3, 6, '男生宿舍楼', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ==================== 学生数据 ====================
-- 共27名学生，分配到5间宿舍
-- 默认密码: 123456 (BCrypt加密后)

INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240001', '柴鼎昀', '高二1班', 1, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240002', '柴盛堃', '高二1班', 1, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240003', '高浩然', '高二1班', 1, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240004', '耿汉', '高二1班', 1, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240005', '宫嘉墨', '高二1班', 1, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240006', '郝瑞东', '高二1班', 1, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240007', '黄逸宸', '高二1班', 2, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240008', '兰天瑞', '高二1班', 2, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240009', '李谊潇', '高二1班', 2, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240010', '李匀灏', '高二1班', 2, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240011', '梁启闻', '高二1班', 2, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240012', '闵子桐', '高二1班', 2, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240013', '史昊轩', '高二1班', 3, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240014', '宋子沺', '高二1班', 3, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240015', '孙升', '高二1班', 3, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240016', '唐健程', '高二1班', 3, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240017', '王卿宇', '高二1班', 3, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240018', '王一梁', '高二1班', 3, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240019', '望智博', '高二1班', 4, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240020', '叶旻垚', '高二1班', 4, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240021', '殷潼奇', '高二1班', 4, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240022', '张宸华', '高二1班', 4, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240023', '张钧奕', '高二1班', 4, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240024', '张若谷', '高二1班', 4, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240025', '张宇森', '高二1班', 5, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240026', '赵荣轩', '高二1班', 5, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO student (student_id, name, class_, dorm_id, role, password, is_active, created_at, updated_at) VALUES ('20240027', '朱祥宇', '高二1班', 5, 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
