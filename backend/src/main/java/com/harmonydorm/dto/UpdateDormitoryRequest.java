package com.harmonydorm.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateDormitoryRequest {

    @Size(max = 50, message = "宿舍号长度不能超过50")
    private String dormNumber;

    @Min(value = 1, message = "楼层必须大于0")
    private Integer floor;

    @Min(value = 1, message = "床位数必须大于0")
    @Max(value = 10, message = "床位数不能超过10")
    private Integer capacity;

    @Size(max = 50, message = "楼栋名称长度不能超过50")
    private String building;
}
