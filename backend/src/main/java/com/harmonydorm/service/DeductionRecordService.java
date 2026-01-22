package com.harmonydorm.service;

import com.harmonydorm.dto.CreateRecordRequest;
import com.harmonydorm.dto.TodayStatisticsResponse;
import com.harmonydorm.dto.UpdateRecordRequest;
import com.harmonydorm.entity.DeductionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface DeductionRecordService {

    DeductionRecord createRecord(CreateRecordRequest request, String recorderId);

    List<DeductionRecord> batchCreateRecords(List<CreateRecordRequest> requests, String recorderId);

    DeductionRecord getRecordById(Integer recordId);

    Page<DeductionRecord> getStudentRecords(String studentId, Pageable pageable);

    List<DeductionRecord> getRecordsByDate(LocalDate date);

    List<DeductionRecord> getRecordsByDateRange(LocalDate startDate, LocalDate endDate);

    TodayStatisticsResponse getTodayStatistics();

    void deleteRecord(Integer recordId);

    DeductionRecord updateRecord(Integer recordId, UpdateRecordRequest request);
}
