package com.harmonydorm.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateRuleRequest {

    @NotBlank(message = "类别不能为空")
    @Pattern(regexp = "内务卫生|纪律|安全", message = "类别必须是：内务卫生、纪律、安全")
    private String category;

    @NotBlank(message = "扣分项名称不能为空")
    @Size(max = 100, message = "扣分项名称长度不能超过100")
    private String itemName;

    @NotNull(message = "分值不能为空")
    @Min(value = 1, message = "分值最小为1")
    @Max(value = 10, message = "分值最大为10")
    private Integer points;

    @Size(max = 500, message = "描述长度不能超过500")
    private String description;
}
