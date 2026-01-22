package com.harmonydorm.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateStudentRequest {

    @Size(max = 100, message = "姓名长度不能超过100")
    private String name;

    @Size(max = 50, message = "班级长度不能超过50")
    private String class_;

    private Integer dormId;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Pattern(regexp = "ADMIN|TEACHER|STUDENT", message = "角色必须是：ADMIN、TEACHER、STUDENT")
    private String role;

    private Boolean isActive;
}
