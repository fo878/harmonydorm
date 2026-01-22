-- 和谐宿舍管理系统 - 初始化数据库脚本
-- 数据库: PostgreSQL

-- 创建数据库
--CREATE DATABASE harmonydorm;
-- \c harmonydorm;

-- 1. 宿舍表
CREATE TABLE dormitory (
    dorm_id SERIAL PRIMARY KEY,
    dorm_number VARCHAR(20) NOT NULL UNIQUE,
    floor INTEGER NOT NULL,
    capacity INTEGER NOT NULL DEFAULT 4,
    building VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE dormitory IS '宿舍信息表';
COMMENT ON COLUMN dormitory.dorm_id IS '宿舍ID';
COMMENT ON COLUMN dormitory.dorm_number IS '宿舍号';
COMMENT ON COLUMN dormitory.floor IS '楼层';
COMMENT ON COLUMN dormitory.capacity IS '床位数';

-- 2. 扣分规则表（可配置）
CREATE TABLE deduction_rule (
    rule_id SERIAL PRIMARY KEY,
    category VARCHAR(20) NOT NULL, -- '内务卫生', '纪律', '安全'
    item_name VARCHAR(100) NOT NULL,
    points INTEGER NOT NULL DEFAULT 1,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (points > 0)
);

COMMENT ON TABLE deduction_rule IS '扣分规则表';
COMMENT ON COLUMN deduction_rule.category IS '扣分类别：内务卫生/纪律/安全';
COMMENT ON COLUMN deduction_rule.item_name IS '扣分项名称';
COMMENT ON COLUMN deduction_rule.points IS '默认扣分数';
COMMENT ON COLUMN deduction_rule.is_active IS '是否启用';

-- 3. 学生表
CREATE TABLE student (
    student_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    class_ VARCHAR(50) NOT NULL,
    dorm_id INTEGER REFERENCES dormitory(dorm_id),
    phone VARCHAR(20),
    role VARCHAR(20) DEFAULT 'STUDENT', -- 'STUDENT', 'TEACHER', 'ADMIN'
    password VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE student IS '学生信息表';
COMMENT ON COLUMN student.student_id IS '学号';
COMMENT ON COLUMN student.class_ IS '班级';
COMMENT ON COLUMN student.dorm_id IS '所属宿舍ID';
COMMENT ON COLUMN student.role IS '角色：学生/班主任/管理员';
COMMENT ON COLUMN student.password IS '密码（BCrypt加密）';
COMMENT ON COLUMN student.is_active IS '是否激活';

-- 4. 扣分记录表
CREATE TABLE deduction_record (
    record_id SERIAL PRIMARY KEY,
    student_id VARCHAR(50) REFERENCES student(student_id),
    rule_id INTEGER REFERENCES deduction_rule(rule_id),
    deduction_date DATE NOT NULL,
    points INTEGER NOT NULL,
    remarks TEXT,
    recorder_id VARCHAR(50) REFERENCES student(student_id), -- 记录人（管理员）
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (points > 0)
);

COMMENT ON TABLE deduction_record IS '扣分记录表';
COMMENT ON COLUMN deduction_record.record_id IS '记录ID';
COMMENT ON COLUMN deduction_record.student_id IS '被扣分学生学号';
COMMENT ON COLUMN deduction_record.rule_id IS '扣分规则ID';
COMMENT ON COLUMN deduction_record.deduction_date IS '扣分日期';
COMMENT ON COLUMN deduction_record.points IS '实际扣分数（可能与规则不同，允许管理员调整）';
COMMENT ON COLUMN deduction_record.remarks IS '备注';
COMMENT ON COLUMN deduction_record.recorder_id IS '记录人ID';

-- 5. 操作日志表（审计）
CREATE TABLE operation_log (
    log_id SERIAL PRIMARY KEY,
    user_id VARCHAR(50) REFERENCES student(student_id),
    operation VARCHAR(50) NOT NULL,
    resource_type VARCHAR(50),
    resource_id VARCHAR(100),
    details TEXT,
    ip_address VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE operation_log IS '操作日志表';

-- 创建索引
CREATE INDEX idx_student_dorm ON student(dorm_id);
CREATE INDEX idx_student_class ON student(class_);
CREATE INDEX idx_student_role ON student(role);
CREATE INDEX idx_deduction_student ON deduction_record(student_id);
CREATE INDEX idx_deduction_date ON deduction_record(deduction_date);
CREATE INDEX idx_deduction_rule ON deduction_record(rule_id);
CREATE INDEX idx_rule_category ON deduction_rule(category);
CREATE INDEX idx_rule_active ON deduction_rule(is_active);
CREATE INDEX idx_log_user ON operation_log(user_id);
CREATE INDEX idx_log_created ON operation_log(created_at);

-- 初始化扣分规则数据
INSERT INTO deduction_rule (category, item_name, points, description) VALUES
-- 内务卫生
('内务卫生', '被子叠放不合格', 1, '被子未按规定叠放'),
('内务卫生', '铺面床单不平整', 1, '床单不平整'),
('内务卫生', '床面禁止摆放杂物', 1, '床上摆放物品'),
('内务卫生', '值日卫生不合格', 1, '值日区域卫生不达标'),
('内务卫生', '置物架、桌子、物品摆放不整齐', 1, '物品摆放混乱'),
('内务卫生', '床下地面、窗台、床棱不干净', 1, '位置不干净'),
('内务卫生', '未将残食果皮纸巾带走', 2, '未清理垃圾'),
('内务卫生', '未将餐后座椅归位', 2, '餐后座椅未归位'),
('内务卫生', '就餐时未对号入座', 2, '就餐位置不对'),

-- 纪律
('纪律', '未按时就寝', 2, '未按时回宿舍'),
('纪律', '未按时回宿舍', 2, '迟到'),
('纪律', '未经批准进宿舍', 2, '未经批准进入宿舍'),
('纪律', '未按时起床、离寝超时', 2, '起床晚、离寝超时'),
('纪律', '洗澡、洗漱、洗衣服超时', 2, '超时使用卫生间'),
('纪律', '带头聚众、起哄、打闹', 3, '聚众起哄'),
('纪律', '串宿、两人合挤一张床', 3, '串宿舍或两人挤床'),
('纪律', '熄灯后聊天影响他人休息', 3, '熄灯后聊天'),
('纪律', '在宿舍吃泡面、吃零食', 3, '宿舍内吃泡面或零食'),
('纪律', '不服从管理、顶撞老师', 5, '不服从管理，顶撞老师'),
('纪律', '打架斗殴、辱骂老师同学', 5, '打架斗殴或辱骂'),
('纪律', '禁止携带烟酒、扑克牌', 5, '携带违禁品'),
('纪律', '损坏公物、恶意破坏公物', 5, '损坏公物'),
('纪律', '禁止携带哑铃、相机、手机', 5, '携带违禁物品'),

-- 安全
('安全', '未按时熄灯、关空调新风', 1, '未按时熄灯或关空调'),
('安全', '未按时拔电蚊香', 1, '未按时拔掉电蚊香'),
('安全', '禁止携带管制刀具', 5, '携带管制刀具'),
('安全', '禁止携带打火机、小剪刀', 5, '携带违禁物品');

-- 创建视图：学生扣分统计
CREATE VIEW v_student_deduction_stats AS
SELECT
    s.student_id,
    s.name,
    s.class_,
    d.dorm_number,
    COUNT(dr.record_id) as total_deductions,
    COALESCE(SUM(dr.points), 0) as total_points
FROM student s
LEFT JOIN dormitory d ON s.dorm_id = d.dorm_id
LEFT JOIN deduction_record dr ON s.student_id = dr.student_id
GROUP BY s.student_id, s.name, s.class_, d.dorm_number;

-- 创建视图：班级扣分统计
CREATE VIEW v_class_deduction_stats AS
SELECT
    s.class_,
    COUNT(DISTINCT s.student_id) as student_count,
    COUNT(dr.record_id) as total_deductions,
    COALESCE(SUM(dr.points), 0) as total_points,
    COALESCE(AVG(dr.points), 0) as avg_points_per_student
FROM student s
LEFT JOIN deduction_record dr ON s.student_id = dr.student_id
GROUP BY s.class_;

-- 创建视图：宿舍扣分统计
CREATE VIEW v_dorm_deduction_stats AS
SELECT
    d.dorm_id,
    d.dorm_number,
    d.floor,
    d.capacity,
    COUNT(s.student_id) as current_students,
    COUNT(dr.record_id) as total_deductions,
    COALESCE(SUM(dr.points), 0) as total_points
FROM dormitory d
LEFT JOIN student s ON d.dorm_id = s.dorm_id
LEFT JOIN deduction_record dr ON s.student_id = dr.student_id
GROUP BY d.dorm_id, d.dorm_number, d.floor, d.capacity;
