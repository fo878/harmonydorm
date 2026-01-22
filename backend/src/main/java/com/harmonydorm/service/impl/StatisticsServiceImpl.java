package com.harmonydorm.service.impl;

import com.harmonydorm.dto.*;
import com.harmonydorm.entity.Dormitory;
import com.harmonydorm.entity.Student;
import com.harmonydorm.repository.DeductionRecordRepository;
import com.harmonydorm.repository.DormitoryRepository;
import com.harmonydorm.repository.StudentRepository;
import com.harmonydorm.service.StatisticsService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    private final StudentRepository studentRepository;
    private final DormitoryRepository dormitoryRepository;
    private final DeductionRecordRepository recordRepository;

    public StatisticsServiceImpl(
            StudentRepository studentRepository,
            DormitoryRepository dormitoryRepository,
            DeductionRecordRepository recordRepository) {
        this.studentRepository = studentRepository;
        this.dormitoryRepository = dormitoryRepository;
        this.recordRepository = recordRepository;
    }

    @Override
    public StudentStatisticsResponse getStudentStatistics(String studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new com.harmonydorm.exception.BusinessException(
                        com.harmonydorm.exception.ErrorCode.STUDENT_NOT_FOUND));

        Long totalDeductions = recordRepository.countByStudentId(studentId);
        Long totalPoints = recordRepository.sumPointsByStudentId(studentId);

        StudentStatisticsResponse response = new StudentStatisticsResponse();
        response.setStudentId(student.getStudentId());
        response.setName(student.getName());
        response.setClass_(student.getClass_());
        response.setTotalDeductions(totalDeductions);
        response.setTotalPoints(totalPoints);

        // 获取宿舍号
        if (student.getDormId() != null) {
            dormitoryRepository.findById(student.getDormId()).ifPresent(dorm -> {
                response.setDormNumber(dorm.getDormNumber());
            });
        }

        // 计算班级排名
        response.setClassRank(calculateClassRank(studentId, student.getClass_()));

        // 计算宿舍排名
        if (student.getDormId() != null) {
            response.setDormRank(calculateDormRank(studentId, student.getDormId()));
        }

        return response;
    }

    @Override
    public List<ClassStatisticsResponse> getClassStatistics(String orderBy) {
        List<Student> allStudents = studentRepository.findAll();
        Map<String, List<Student>> classMap = allStudents.stream()
                .collect(Collectors.groupingBy(Student::getClass_));

        List<ClassStatisticsResponse> responses = new ArrayList<>();

        for (Map.Entry<String, List<Student>> entry : classMap.entrySet()) {
            String className = entry.getKey();
            List<Student> students = entry.getValue();

            ClassStatisticsResponse response = calculateClassStatistics(className, students);
            responses.add(response);
        }

        // 排序
        sortClassStatistics(responses, orderBy);

        // 设置排名
        for (int i = 0; i < responses.size(); i++) {
            responses.get(i).setRank(i + 1);
        }

        return responses;
    }

    @Override
    public ClassStatisticsResponse getClassStatisticsByClass(String class_) {
        List<Student> students = studentRepository.findByClass_(class_);
        return calculateClassStatistics(class_, students);
    }

    @Override
    public List<DormitoryStatisticsResponse> getDormitoryStatistics(Integer floor, String orderBy) {
        List<Dormitory> dormitories;

        if (floor != null) {
            dormitories = dormitoryRepository.findByFloor(floor);
        } else {
            dormitories = dormitoryRepository.findAll();
        }

        List<DormitoryStatisticsResponse> responses = new ArrayList<>();

        for (Dormitory dorm : dormitories) {
            DormitoryStatisticsResponse response = calculateDormitoryStatistics(dorm);
            responses.add(response);
        }

        // 排序
        sortDormitoryStatistics(responses, orderBy);

        // 设置排名
        for (int i = 0; i < responses.size(); i++) {
            responses.get(i).setRank(i + 1);
        }

        return responses;
    }

    @Override
    public DormitoryStatisticsResponse getDormitoryStatisticsById(Integer dormId) {
        Dormitory dormitory = dormitoryRepository.findById(dormId)
                .orElseThrow(() -> new com.harmonydorm.exception.BusinessException(
                        com.harmonydorm.exception.ErrorCode.DORMITORY_NOT_FOUND));

        return calculateDormitoryStatistics(dormitory);
    }

    @Override
    public OverallStatisticsResponse getOverallStatistics() {
        long totalStudents = studentRepository.count();
        long totalDormitories = dormitoryRepository.count();

        List<com.harmonydorm.entity.DeductionRecord> allRecords = recordRepository.findAll();
        long totalRecords = allRecords.size();
        long totalPoints = allRecords.stream().mapToLong(com.harmonydorm.entity.DeductionRecord::getPoints).sum();

        double avgPointsPerStudent = totalStudents > 0 ? (double) totalPoints / totalStudents : 0;

        OverallStatisticsResponse response = new OverallStatisticsResponse();
        response.setTotalStudents(totalStudents);
        response.setTotalDormitories(totalDormitories);
        response.setTotalRecords(totalRecords);
        response.setTotalPoints(totalPoints);
        response.setAvgPointsPerStudent(avgPointsPerStudent);

        return response;
    }

    @Override
    public TrendStatisticsResponse getTrendData(LocalDate startDate, LocalDate endDate) {
        List<com.harmonydorm.entity.DeductionRecord> records =
                recordRepository.findByDeductionDateBetween(startDate, endDate);

        Map<String, Integer> dailyData = new HashMap<>();
        long totalPoints = 0;

        for (com.harmonydorm.entity.DeductionRecord record : records) {
            String dateKey = record.getDeductionDate().toString();
            dailyData.put(dateKey, dailyData.getOrDefault(dateKey, 0) + 1);
            totalPoints += record.getPoints();
        }

        TrendStatisticsResponse response = new TrendStatisticsResponse();
        response.setDailyData(dailyData);
        response.setTotalRecords((long) records.size());
        response.setTotalPoints(totalPoints);

        return response;
    }

    private ClassStatisticsResponse calculateClassStatistics(String className, List<Student> students) {
        long totalPoints = 0;
        long totalDeductions = 0;

        for (Student student : students) {
            Long points = recordRepository.sumPointsByStudentId(student.getStudentId());
            Long count = recordRepository.countByStudentId(student.getStudentId());
            totalPoints += points;
            totalDeductions += count;
        }

        double avgPoints = students.size() > 0 ? (double) totalPoints / students.size() : 0;

        ClassStatisticsResponse response = new ClassStatisticsResponse();
        response.setClass_(className);
        response.setStudentCount(students.size());
        response.setTotalDeductions(totalDeductions);
        response.setTotalPoints(totalPoints);
        response.setAvgPoints(avgPoints);

        return response;
    }

    private DormitoryStatisticsResponse calculateDormitoryStatistics(Dormitory dorm) {
        List<Student> students = studentRepository.findByDormId(dorm.getDormId());
        int currentStudents = students.size();

        long totalPoints = 0;
        long totalDeductions = 0;

        for (Student student : students) {
            Long points = recordRepository.sumPointsByStudentId(student.getStudentId());
            Long count = recordRepository.countByStudentId(student.getStudentId());
            totalPoints += points;
            totalDeductions += count;
        }

        double avgPoints = currentStudents > 0 ? (double) totalPoints / currentStudents : 0;

        DormitoryStatisticsResponse response = new DormitoryStatisticsResponse();
        response.setDormId(dorm.getDormId());
        response.setDormNumber(dorm.getDormNumber());
        response.setFloor(dorm.getFloor());
        response.setCurrentStudents(currentStudents);
        response.setTotalDeductions(totalDeductions);
        response.setTotalPoints(totalPoints);
        response.setAvgPoints(avgPoints);

        return response;
    }

    private Integer calculateClassRank(String studentId, String className) {
        List<Student> classmates = studentRepository.findByClass_(className);

        Map<String, Long> pointsMap = new HashMap<>();
        for (Student s : classmates) {
            Long points = recordRepository.sumPointsByStudentId(s.getStudentId());
            pointsMap.put(s.getStudentId(), points);
        }

        Long studentPoints = pointsMap.get(studentId);

        long rank = pointsMap.values().stream()
                .filter(points -> points < studentPoints)
                .count();

        return (int) rank + 1;
    }

    private Integer calculateDormRank(String studentId, Integer dormId) {
        List<Student> dormMates = studentRepository.findByDormId(dormId);

        Map<String, Long> pointsMap = new HashMap<>();
        for (Student s : dormMates) {
            Long points = recordRepository.sumPointsByStudentId(s.getStudentId());
            pointsMap.put(s.getStudentId(), points);
        }

        Long studentPoints = pointsMap.get(studentId);

        long rank = pointsMap.values().stream()
                .filter(points -> points < studentPoints)
                .count();

        return (int) rank + 1;
    }

    private void sortClassStatistics(List<ClassStatisticsResponse> list, String orderBy) {
        if (orderBy == null) orderBy = "totalPoints";

        switch (orderBy) {
            case "avgPoints":
                list.sort(Comparator.comparing(ClassStatisticsResponse::getAvgPoints));
                break;
            case "totalDeductions":
                list.sort(Comparator.comparing(ClassStatisticsResponse::getTotalDeductions));
                break;
            case "totalPoints":
            default:
                list.sort(Comparator.comparing(ClassStatisticsResponse::getTotalPoints));
                break;
        }
    }

    private void sortDormitoryStatistics(List<DormitoryStatisticsResponse> list, String orderBy) {
        if (orderBy == null) orderBy = "totalPoints";

        switch (orderBy) {
            case "avgPoints":
                list.sort(Comparator.comparing(DormitoryStatisticsResponse::getAvgPoints));
                break;
            case "totalDeductions":
                list.sort(Comparator.comparing(DormitoryStatisticsResponse::getTotalDeductions));
                break;
            case "totalPoints":
            default:
                list.sort(Comparator.comparing(DormitoryStatisticsResponse::getTotalPoints));
                break;
        }
    }
}
