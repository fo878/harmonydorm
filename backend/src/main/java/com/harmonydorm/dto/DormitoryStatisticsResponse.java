package com.harmonydorm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DormitoryStatisticsResponse {

    private Integer dormId;
    private String dormNumber;
    private Integer floor;
    private Integer currentStudents;
    private Long totalDeductions;
    private Long totalPoints;
    private Double avgPoints;
    private Double avgPointsPerStudent;
    private Integer rank;
}
