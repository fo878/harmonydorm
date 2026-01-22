package com.harmonydorm.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RuleStatusRequest {

    @NotNull(message = "状态不能为空")
    private Boolean isActive;
}
