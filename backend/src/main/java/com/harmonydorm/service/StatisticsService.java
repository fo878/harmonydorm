package com.harmonydorm.service;

import com.harmonydorm.dto.*;

import java.time.LocalDate;
import java.util.List;

public interface StatisticsService {

    StudentStatisticsResponse getStudentStatistics(String studentId);

    List<ClassStatisticsResponse> getClassStatistics(String orderBy);

    ClassStatisticsResponse getClassStatisticsByClass(String class_);

    List<DormitoryStatisticsResponse> getDormitoryStatistics(Integer floor, String orderBy);

    DormitoryStatisticsResponse getDormitoryStatisticsById(Integer dormId);

    OverallStatisticsResponse getOverallStatistics();

    TrendStatisticsResponse getTrendData(LocalDate startDate, LocalDate endDate);
}
