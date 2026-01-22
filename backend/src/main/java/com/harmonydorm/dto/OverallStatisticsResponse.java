package com.harmonydorm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OverallStatisticsResponse {

    private Long totalStudents;
    private Long totalDormitories;
    private Long totalRecords;
    private Long totalPoints;
    private Double avgPointsPerStudent;
}
