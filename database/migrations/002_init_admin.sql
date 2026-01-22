-- 初始化管理员账号
-- 密码: admin123 (BCrypt加密)
-- 注意: 实际部署时应修改默认密码

-- 创建管理员账号
INSERT INTO student (student_id, name, class_, dorm_id, phone, role, password, is_active)
VALUES (
    'admin',
    '系统管理员',
    'ADMIN',
    NULL,
    NULL,
    'ADMIN',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EQPyRl/A0jW2p4VzW0K10q', -- admin123
    TRUE
)
ON CONFLICT (student_id) DO UPDATE SET
    name = EXCLUDED.name,
    role = EXCLUDED.role,
    password = EXCLUDED.password,
    is_active = EXCLUDED.is_active;

-- 创建测试班主任账号
INSERT INTO student (student_id, name, class_, dorm_id, phone, role, password, is_active)
VALUES (
    'teacher001',
    '张老师',
    '高一1班',
    NULL,
    '13800138001',
    'TEACHER',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EQPyRl/A0jW2p4VzW0K10q', -- admin123
    TRUE
)
ON CONFLICT (student_id) DO UPDATE SET
    name = EXCLUDED.name,
    class_ = EXCLUDED.class_,
    role = EXCLUDED.role,
    password = EXCLUDED.password,
    is_active = EXCLUDED.is_active;

-- 创建测试学生账号
INSERT INTO student (student_id, name, class_, dorm_id, phone, role, password, is_active)
VALUES
    ('2024001', '张三', '高一1班', 1, '13800138002', 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EQPyRl/A0jW2p4VzW0K10q', TRUE),
    ('2024002', '李四', '高一1班', 1, '13800138003', 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EQPyRl/A0jW2p4VzW0K10q', TRUE),
    ('2024003', '王五', '高一2班', 2, '13800138004', 'STUDENT', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EQPyRl/A0jW2p4VzW0K10q', TRUE)
ON CONFLICT (student_id) DO UPDATE SET
    name = EXCLUDED.name,
    class_ = EXCLUDED.class_,
    dorm_id = EXCLUDED.dorm_id,
    password = EXCLUDED.password,
    is_active = EXCLUDED.is_active;

-- 创建测试宿舍
INSERT INTO dormitory (dorm_id, dorm_number, floor, capacity, building)
VALUES
    (1, '101', 1, 4, 'A栋'),
    (2, '102', 1, 4, 'A栋'),
    (3, '201', 2, 4, 'A栋')
ON CONFLICT (dorm_id) DO UPDATE SET
    dorm_number = EXCLUDED.dorm_number,
    floor = EXCLUDED.floor,
    capacity = EXCLUDED.capacity,
    building = EXCLUDED.building;
