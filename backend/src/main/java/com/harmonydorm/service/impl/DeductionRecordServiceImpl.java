package com.harmonydorm.service.impl;

import com.harmonydorm.dto.CreateRecordRequest;
import com.harmonydorm.dto.RuleStatistics;
import com.harmonydorm.dto.TodayStatisticsResponse;
import com.harmonydorm.dto.UpdateRecordRequest;
import com.harmonydorm.entity.DeductionRecord;
import com.harmonydorm.entity.DeductionRule;
import com.harmonydorm.entity.Student;
import com.harmonydorm.exception.BusinessException;
import com.harmonydorm.exception.ErrorCode;
import com.harmonydorm.repository.DeductionRecordRepository;
import com.harmonydorm.repository.DeductionRuleRepository;
import com.harmonydorm.repository.StudentRepository;
import com.harmonydorm.service.DeductionRecordService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeductionRecordServiceImpl implements DeductionRecordService {

    private final DeductionRecordRepository recordRepository;
    private final StudentRepository studentRepository;
    private final DeductionRuleRepository ruleRepository;

    public DeductionRecordServiceImpl(
            DeductionRecordRepository recordRepository,
            StudentRepository studentRepository,
            DeductionRuleRepository ruleRepository) {
        this.recordRepository = recordRepository;
        this.studentRepository = studentRepository;
        this.ruleRepository = ruleRepository;
    }

    @Override
    @Transactional
    public DeductionRecord createRecord(CreateRecordRequest request, String recorderId) {
        // 验证学生存在
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));

        // 验证规则存在且启用
        DeductionRule rule = ruleRepository.findById(request.getRuleId())
                .orElseThrow(() -> new BusinessException(ErrorCode.RULE_NOT_FOUND));

        if (!rule.getIsActive()) {
            throw new BusinessException(ErrorCode.RULE_NOT_FOUND, "该规则已被禁用");
        }

        DeductionRecord record = new DeductionRecord();
        record.setStudentId(request.getStudentId());
        record.setRuleId(request.getRuleId());
        record.setDeductionDate(request.getDeductionDate());
        record.setPoints(request.getPoints());
        record.setRemarks(request.getRemarks());
        record.setRecorderId(recorderId);

        return recordRepository.save(record);
    }

    @Override
    @Transactional
    public List<DeductionRecord> batchCreateRecords(List<CreateRecordRequest> requests, String recorderId) {
        return requests.stream()
                .map(request -> createRecord(request, recorderId))
                .collect(Collectors.toList());
    }

    @Override
    public DeductionRecord getRecordById(Integer recordId) {
        return recordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RECORD_NOT_FOUND));
    }

    @Override
    public Page<DeductionRecord> getStudentRecords(String studentId, Pageable pageable) {
        return recordRepository.findByStudentIdOrderByDeductionDateDesc(studentId, pageable);
    }

    @Override
    public List<DeductionRecord> getRecordsByDate(LocalDate date) {
        return recordRepository.findByDeductionDate(date);
    }

    @Override
    public List<DeductionRecord> getRecordsByDateRange(LocalDate startDate, LocalDate endDate) {
        return recordRepository.findByDeductionDateBetween(startDate, endDate);
    }

    @Override
    public TodayStatisticsResponse getTodayStatistics() {
        LocalDate today = LocalDate.now();

        // 获取今日所有扣分记录
        List<DeductionRecord> todayRecords = recordRepository.findByDeductionDate(today);

        Long totalCount = (long) todayRecords.size();
        Long totalPoints = todayRecords.stream()
                .mapToLong(DeductionRecord::getPoints)
                .sum();

        // 统计各扣分项出现次数
        List<RuleStatistics> topItems = recordRepository.countByRuleGroupByDate(today);

        TodayStatisticsResponse response = new TodayStatisticsResponse();
        response.setDate(today);
        response.setTotalCount(totalCount);
        response.setTotalPoints(totalPoints);
        response.setTopItems(topItems);

        return response;
    }

    @Override
    @Transactional
    public void deleteRecord(Integer recordId) {
        DeductionRecord record = getRecordById(recordId);
        recordRepository.delete(record);
    }

    @Override
    @Transactional
    public DeductionRecord updateRecord(Integer recordId, UpdateRecordRequest request) {
        DeductionRecord record = getRecordById(recordId);

        if (request.getStudentId() != null) {
            studentRepository.findById(request.getStudentId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));
            record.setStudentId(request.getStudentId());
        }
        if (request.getRuleId() != null) {
            DeductionRule rule = ruleRepository.findById(request.getRuleId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.RULE_NOT_FOUND));
            if (!rule.getIsActive()) {
                throw new BusinessException(ErrorCode.RULE_NOT_FOUND, "该规则已被禁用");
            }
            record.setRuleId(request.getRuleId());
        }
        if (request.getDeductionDate() != null) {
            record.setDeductionDate(request.getDeductionDate());
        }
        if (request.getPoints() != null) {
            record.setPoints(request.getPoints());
        }
        if (request.getRemarks() != null) {
            record.setRemarks(request.getRemarks());
        }

        return recordRepository.save(record);
    }
}
