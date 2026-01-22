package com.harmonydorm.service;

import java.time.LocalDate;
import java.util.List;

public interface ExportService {

    byte[] exportClassStatistics(List<String> classes);

    byte[] exportStudentRecords(String studentId);

    byte[] exportDormitoryStatistics(Integer floor);

    byte[] exportRecordsByDateRange(LocalDate startDate, LocalDate endDate);
}
