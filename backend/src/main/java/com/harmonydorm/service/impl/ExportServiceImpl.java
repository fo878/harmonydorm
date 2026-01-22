package com.harmonydorm.service.impl;

import com.harmonydorm.dto.ClassStatisticsResponse;
import com.harmonydorm.dto.DormitoryStatisticsResponse;
import com.harmonydorm.dto.StudentStatisticsResponse;
import com.harmonydorm.entity.DeductionRecord;
import com.harmonydorm.entity.Dormitory;
import com.harmonydorm.entity.Student;
import com.harmonydorm.repository.DeductionRecordRepository;
import com.harmonydorm.repository.DormitoryRepository;
import com.harmonydorm.repository.StudentRepository;
import com.harmonydorm.service.ExportService;
import com.harmonydorm.service.StatisticsService;
import com.harmonydorm.utils.ExcelUtil;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExportServiceImpl implements ExportService {

    private final StatisticsService statisticsService;
    private final StudentRepository studentRepository;
    private final DormitoryRepository dormitoryRepository;
    private final DeductionRecordRepository recordRepository;

    public ExportServiceImpl(
            StatisticsService statisticsService,
            StudentRepository studentRepository,
            DormitoryRepository dormitoryRepository,
            DeductionRecordRepository recordRepository) {
        this.statisticsService = statisticsService;
        this.studentRepository = studentRepository;
        this.dormitoryRepository = dormitoryRepository;
        this.recordRepository = recordRepository;
    }

    @Override
    public byte[] exportClassStatistics(List<String> classes) {
        List<ClassStatisticsResponse> statsList;
        if (classes == null || classes.isEmpty()) {
            statsList = statisticsService.getClassStatistics("totalPoints");
        } else {
            statsList = classes.stream()
                    .map(statisticsService::getClassStatisticsByClass)
                    .collect(Collectors.toList());
        }

        List<String> headers = Arrays.asList("班级", "学生人数", "扣分次数", "总扣分", "平均扣分", "排名");
        List<List<Object>> data = new ArrayList<>();

        for (ClassStatisticsResponse stats : statsList) {
            List<Object> row = new ArrayList<>();
            row.add(stats.getClass_());
            row.add(stats.getStudentCount());
            row.add(stats.getTotalDeductions());
            row.add(stats.getTotalPoints());
            row.add(String.format("%.2f", stats.getAvgPoints()));
            row.add(stats.getRank());
            data.add(row);
        }

        try {
            return ExcelUtil.exportToExcel(headers, data);
        } catch (IOException e) {
            throw new RuntimeException("导出失败", e);
        }
    }

    @Override
    public byte[] exportStudentRecords(String studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new com.harmonydorm.exception.BusinessException(
                        com.harmonydorm.exception.ErrorCode.STUDENT_NOT_FOUND));

        List<DeductionRecord> records = recordRepository
                .findByStudentIdOrderByDeductionDateDesc(studentId);

        List<String> headers = Arrays.asList("学号", "姓名", "班级", "宿舍", "日期", "扣分项", "分数", "备注", "记录人");
        List<List<Object>> data = new ArrayList<>();

        for (DeductionRecord record : records) {
            List<Object> row = new ArrayList<>();
            row.add(student.getStudentId());
            row.add(student.getName());
            row.add(student.getClass_());

            // 获取宿舍号
            String dormNumber = "";
            if (student.getDormId() != null) {
                dormNumber = dormitoryRepository.findById(student.getDormId())
                        .map(Dormitory::getDormNumber)
                        .orElse("");
            }
            row.add(dormNumber);

            row.add(record.getDeductionDate());

            // 获取扣分项名称
            String itemName = record.getRule() != null ? record.getRule().getItemName() : "";
            row.add(itemName);

            row.add(record.getPoints());
            row.add(record.getRemarks() != null ? record.getRemarks() : "");
            row.add(record.getRecorderId() != null ? record.getRecorderId() : "");

            data.add(row);
        }

        try {
            return ExcelUtil.exportToExcel(headers, data);
        } catch (IOException e) {
            throw new RuntimeException("导出失败", e);
        }
    }

    @Override
    public byte[] exportDormitoryStatistics(Integer floor) {
        List<DormitoryStatisticsResponse> statsList = statisticsService.getDormitoryStatistics(floor, "totalPoints");

        List<String> headers = Arrays.asList("宿舍号", "楼层", "当前人数", "扣分次数", "总扣分", "人均扣分", "排名");
        List<List<Object>> data = new ArrayList<>();

        for (DormitoryStatisticsResponse stats : statsList) {
            List<Object> row = new ArrayList<>();
            row.add(stats.getDormNumber());
            row.add(stats.getFloor());
            row.add(stats.getCurrentStudents());
            row.add(stats.getTotalDeductions());
            row.add(stats.getTotalPoints());
            row.add(String.format("%.2f", stats.getAvgPoints()));
            row.add(stats.getRank());
            data.add(row);
        }

        try {
            return ExcelUtil.exportToExcel(headers, data);
        } catch (IOException e) {
            throw new RuntimeException("导出失败", e);
        }
    }

    @Override
    public byte[] exportRecordsByDateRange(LocalDate startDate, LocalDate endDate) {
        List<DeductionRecord> records = recordRepository.findByDeductionDateBetween(startDate, endDate);

        List<String> headers = Arrays.asList("日期", "学号", "姓名", "班级", "扣分项", "分数", "备注", "记录人");
        List<List<Object>> data = new ArrayList<>();

        for (DeductionRecord record : records) {
            Student student = studentRepository.findById(record.getStudentId()).orElse(null);
            if (student == null) continue;

            List<Object> row = new ArrayList<>();
            row.add(record.getDeductionDate());
            row.add(student.getStudentId());
            row.add(student.getName());
            row.add(student.getClass_());

            String itemName = record.getRule() != null ? record.getRule().getItemName() : "";
            row.add(itemName);

            row.add(record.getPoints());
            row.add(record.getRemarks() != null ? record.getRemarks() : "");
            row.add(record.getRecorderId() != null ? record.getRecorderId() : "");

            data.add(row);
        }

        try {
            return ExcelUtil.exportToExcel(headers, data);
        } catch (IOException e) {
            throw new RuntimeException("导出失败", e);
        }
    }
}
