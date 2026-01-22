package com.harmonydorm.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateStudentRequest {

    @NotBlank(message = "学号不能为空")
    @Size(max = 50, message = "学号长度不能超过50")
    private String studentId;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 100, message = "姓名长度不能超过100")
    private String name;

    @NotBlank(message = "班级不能为空")
    @Size(max = 50, message = "班级长度不能超过50")
    private String class_;

    private Integer dormId;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "ADMIN|TEACHER|STUDENT", message = "角色必须是：ADMIN、TEACHER、STUDENT")
    private String role;

    private String password;
}
