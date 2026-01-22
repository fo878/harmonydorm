package com.harmonydorm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentStatisticsResponse {

    private String studentId;
    private String name;
    private String class_;
    private String dormNumber;
    private Long totalDeductions;
    private Long totalPoints;
    private Integer classRank;
    private Integer dormRank;
}
