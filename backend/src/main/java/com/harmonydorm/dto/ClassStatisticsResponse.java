package com.harmonydorm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassStatisticsResponse {

    private String class_;
    private Integer studentCount;
    private Long totalDeductions;
    private Long totalPoints;
    private Double avgPoints;
    private Integer rank;
}
