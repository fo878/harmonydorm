package com.harmonydorm.service.impl;

import com.harmonydorm.dto.LoginRequest;
import com.harmonydorm.dto.LoginResponse;
import com.harmonydorm.dto.UserInfo;
import com.harmonydorm.entity.Student;
import com.harmonydorm.exception.BusinessException;
import com.harmonydorm.exception.ErrorCode;
import com.harmonydorm.repository.StudentRepository;
import com.harmonydorm.service.AuthService;
import com.harmonydorm.utils.JwtUtil;
import com.harmonydorm.utils.PasswordUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final StudentRepository studentRepository;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(StudentRepository studentRepository, JwtUtil jwtUtil) {
        this.studentRepository = studentRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // 查找学生
        Student student = studentRepository.findByStudentId(request.getStudentId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        // 检查账户是否激活
        if (!student.getIsActive()) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "账户已被禁用");
        }

        // 验证密码
        if (student.getPassword() == null || !PasswordUtil.matches(request.getPassword(), student.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_PASSWORD);
        }

        // 生成 JWT Token
        String token = jwtUtil.generateToken(
                student.getStudentId(),
                student.getRole(),
                student.getStudentId()
        );

        // 构建用户信息
        UserInfo userInfo = new UserInfo();
        userInfo.setStudentId(student.getStudentId());
        userInfo.setName(student.getName());
        userInfo.setRole(student.getRole());
        userInfo.setClass_(student.getClass_());
        userInfo.setDormId(student.getDormId());

        return new LoginResponse(token, userInfo);
    }

    @Override
    public void logout(String token) {
        // JWT 是无状态的，logout 只需要在客户端删除 token
        // 如果需要实现 token 黑名单，可以使用 Redis 存储
    }
}
