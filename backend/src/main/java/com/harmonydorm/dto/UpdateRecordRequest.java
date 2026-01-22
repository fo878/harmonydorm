package com.harmonydorm.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateRecordRequest {

    private String studentId;

    private Integer ruleId;

    @PastOrPresent(message = "扣分日期不能是未来")
    private LocalDate deductionDate;

    @Min(value = 1, message = "扣分数最小为1")
    @Max(value = 10, message = "扣分数最大为10")
    private Integer points;

    @Size(max = 500, message = "备注长度不能超过500")
    private String remarks;
}
