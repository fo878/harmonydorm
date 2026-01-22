package com.harmonydorm.config;

import com.harmonydorm.entity.Dormitory;
import com.harmonydorm.entity.Student;
import com.harmonydorm.repository.DormitoryRepository;
import com.harmonydorm.repository.StudentRepository;
import com.harmonydorm.utils.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 数据初始化器
 * 在应用启动时自动创建管理员账号和测试数据
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final DormitoryRepository dormitoryRepository;

    public DataInitializer(StudentRepository studentRepository, DormitoryRepository dormitoryRepository) {
        this.studentRepository = studentRepository;
        this.dormitoryRepository = dormitoryRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        initAdmin();
        initDormitories();
        initTestUsers();
    }

    /**
     * 初始化管理员账号
     */
    private void initAdmin() {
        Optional<Student> adminOpt = studentRepository.findById("admin");

        if (adminOpt.isEmpty()) {
            Student admin = new Student();
            admin.setStudentId("admin");
            admin.setName("系统管理员");
            admin.setClass_("ADMIN");
            admin.setRole("ADMIN");
            admin.setPassword(PasswordUtil.encode("admin123"));
            admin.setIsActive(true);

            studentRepository.save(admin);
            System.out.println("✓ 管理员账号已创建 - 用户名: admin, 密码: admin123");
        } else {
            // 确保管理员密码正确
            Student admin = adminOpt.get();
            if (!PasswordUtil.matches("admin123", admin.getPassword())) {
                admin.setPassword(PasswordUtil.encode("admin123"));
                studentRepository.save(admin);
                System.out.println("✓ 管理员密码已重置为: admin123");
            }
        }
    }

    /**
     * 初始化测试宿舍
     */
    private void initDormitories() {
        if (dormitoryRepository.count() == 0) {
            Dormitory d1 = new Dormitory();
            d1.setDormNumber("101");
            d1.setFloor(1);
            d1.setCapacity(4);
            d1.setBuilding("A栋");
            dormitoryRepository.save(d1);

            Dormitory d2 = new Dormitory();
            d2.setDormNumber("102");
            d2.setFloor(1);
            d2.setCapacity(4);
            d2.setBuilding("A栋");
            dormitoryRepository.save(d2);

            Dormitory d3 = new Dormitory();
            d3.setDormNumber("201");
            d3.setFloor(2);
            d3.setCapacity(4);
            d3.setBuilding("A栋");
            dormitoryRepository.save(d3);

            System.out.println("✓ 测试宿舍数据已创建");
        }
    }

    /**
     * 初始化测试用户
     */
    private void initTestUsers() {
        // 创建测试班主任
        createTestUserIfNeeded("teacher001", "张老师", "高一1班", null, "TEACHER");
        createTestUserIfNeeded("teacher002", "李老师", "高一2班", null, "TEACHER");

        // 创建测试学生
        createTestUserIfNeeded("2024001", "张三", "高一1班", 1, "STUDENT");
        createTestUserIfNeeded("2024002", "李四", "高一1班", 1, "STUDENT");
        createTestUserIfNeeded("2024003", "王五", "高一1班", 2, "STUDENT");
        createTestUserIfNeeded("2024004", "赵六", "高一2班", 2, "STUDENT");

        System.out.println("✓ 测试用户账号已创建（密码均为: admin123）");
    }

    private void createTestUserIfNeeded(String studentId, String name, String className, Integer dormId, String role) {
        Optional<Student> existing = studentRepository.findById(studentId);

        if (existing.isEmpty()) {
            Student student = new Student();
            student.setStudentId(studentId);
            student.setName(name);
            student.setClass_(className);
            student.setDormId(dormId);
            student.setPhone("13800138000");
            student.setRole(role);
            student.setPassword(PasswordUtil.encode("admin123"));
            student.setIsActive(true);

            studentRepository.save(student);
        }
    }
}
