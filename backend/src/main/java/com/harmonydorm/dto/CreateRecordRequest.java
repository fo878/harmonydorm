package com.harmonydorm.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateRecordRequest {

    @NotBlank(message = "学号不能为空")
    private String studentId;

    @NotNull(message = "规则ID不能为空")
    private Integer ruleId;

    @NotNull(message = "扣分日期不能为空")
    @PastOrPresent(message = "扣分日期不能是未来")
    private LocalDate deductionDate;

    @NotNull(message = "扣分数不能为空")
    @Min(value = 1, message = "扣分数最小为1")
    @Max(value = 10, message = "扣分数最大为10")
    private Integer points;

    @Size(max = 500, message = "备注长度不能超过500")
    private String remarks;
}
