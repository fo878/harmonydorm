package com.harmonydorm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrendStatisticsResponse {

    private Map<String, Integer> dailyData;
    private Long totalRecords;
    private Long totalPoints;
}
