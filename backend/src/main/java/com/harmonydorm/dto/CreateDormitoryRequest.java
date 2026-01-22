package com.harmonydorm.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateDormitoryRequest {

    @NotBlank(message = "宿舍号不能为空")
    @Size(max = 50, message = "宿舍号长度不能超过50")
    private String dormNumber;

    @NotNull(message = "楼层不能为空")
    @Min(value = 1, message = "楼层必须大于0")
    private Integer floor;

    @NotNull(message = "床位数不能为空")
    @Min(value = 1, message = "床位数必须大于0")
    @Max(value = 10, message = "床位数不能超过10")
    private Integer capacity;

    @Size(max = 50, message = "楼栋名称长度不能超过50")
    private String building;
}
