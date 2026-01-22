package com.harmonydorm.service.impl;

import com.harmonydorm.dto.CreateDormitoryRequest;
import com.harmonydorm.dto.DormitoryStatisticsResponse;
import com.harmonydorm.dto.UpdateDormitoryRequest;
import com.harmonydorm.entity.Dormitory;
import com.harmonydorm.entity.DeductionRecord;
import com.harmonydorm.exception.BusinessException;
import com.harmonydorm.exception.ErrorCode;
import com.harmonydorm.repository.DormitoryRepository;
import com.harmonydorm.repository.DeductionRecordRepository;
import com.harmonydorm.repository.StudentRepository;
import com.harmonydorm.service.DormitoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DormitoryServiceImpl implements DormitoryService {

    private final DormitoryRepository dormitoryRepository;
    private final StudentRepository studentRepository;
    private final DeductionRecordRepository recordRepository;

    public DormitoryServiceImpl(
            DormitoryRepository dormitoryRepository,
            StudentRepository studentRepository,
            DeductionRecordRepository recordRepository) {
        this.dormitoryRepository = dormitoryRepository;
        this.studentRepository = studentRepository;
        this.recordRepository = recordRepository;
    }

    @Override
    @Transactional
    public Dormitory createDormitory(CreateDormitoryRequest request) {
        // 检查宿舍号是否已存在
        if (dormitoryRepository.existsByDormNumber(request.getDormNumber())) {
            throw new BusinessException(ErrorCode.DORMITORY_ALREADY_EXISTS);
        }

        Dormitory dormitory = new Dormitory();
        dormitory.setDormNumber(request.getDormNumber());
        dormitory.setFloor(request.getFloor());
        dormitory.setCapacity(request.getCapacity());
        dormitory.setBuilding(request.getBuilding());

        return dormitoryRepository.save(dormitory);
    }

    @Override
    @Transactional
    public List<Dormitory> batchCreateDormitories(List<CreateDormitoryRequest> requests) {
        return requests.stream()
                .map(this::createDormitory)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Dormitory updateDormitory(Integer dormId, UpdateDormitoryRequest request) {
        Dormitory dormitory = getDormitoryById(dormId);

        if (request.getDormNumber() != null) {
            // 检查宿舍号是否已被其他宿舍使用
            dormitoryRepository.findByDormNumber(request.getDormNumber())
                    .ifPresent(existing -> {
                        if (!existing.getDormId().equals(dormId)) {
                            throw new BusinessException(ErrorCode.DORMITORY_ALREADY_EXISTS);
                        }
                    });
            dormitory.setDormNumber(request.getDormNumber());
        }
        if (request.getFloor() != null) {
            dormitory.setFloor(request.getFloor());
        }
        if (request.getCapacity() != null) {
            dormitory.setCapacity(request.getCapacity());
        }
        if (request.getBuilding() != null) {
            dormitory.setBuilding(request.getBuilding());
        }

        return dormitoryRepository.save(dormitory);
    }

    @Override
    @Transactional
    public void deleteDormitory(Integer dormId) {
        Dormitory dormitory = getDormitoryById(dormId);

        // 检查是否有学生
        List<com.harmonydorm.entity.Student> students = studentRepository.findByDormId(dormId);
        if (!students.isEmpty()) {
            throw new BusinessException(ErrorCode.DORMITORY_NOT_FOUND,
                    "该宿舍还有 " + students.size() + " 名学生，无法删除");
        }

        dormitoryRepository.delete(dormitory);
    }

    @Override
    public Dormitory getDormitoryById(Integer dormId) {
        return dormitoryRepository.findById(dormId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DORMITORY_NOT_FOUND));
    }

    @Override
    public List<Dormitory> getAllDormitories() {
        return dormitoryRepository.findAll();
    }

    @Override
    public List<Dormitory> getDormitoriesByFloor(Integer floor) {
        return dormitoryRepository.findByFloor(floor);
    }

    @Override
    public List<Dormitory> getDormitoriesByBuilding(String building) {
        return dormitoryRepository.findByBuilding(building);
    }

    @Override
    public Dormitory getDormitoryByNumber(String dormNumber) {
        return dormitoryRepository.findByDormNumber(dormNumber)
                .orElseThrow(() -> new BusinessException(ErrorCode.DORMITORY_NOT_FOUND));
    }

    @Override
    public DormitoryStatisticsResponse getDormitoryStatistics(Integer dormId) {
        Dormitory dormitory = getDormitoryById(dormId);

        // 获取宿舍内的学生
        List<com.harmonydorm.entity.Student> students = studentRepository.findByDormId(dormId);
        int currentStudents = students.size();

        // 获取所有学生的扣分记录
        List<String> studentIds = students.stream()
                .map(com.harmonydorm.entity.Student::getStudentId)
                .collect(Collectors.toList());

        long totalDeductions = 0;
        long totalPoints = 0;

        for (String studentId : studentIds) {
            Long points = recordRepository.sumPointsByStudentId(studentId);
            Long count = recordRepository.countByStudentId(studentId);
            totalPoints += points;
            totalDeductions += count;
        }

        double avgPointsPerStudent = currentStudents > 0 ? (double) totalPoints / currentStudents : 0;

        DormitoryStatisticsResponse response = new DormitoryStatisticsResponse();
        response.setDormId(dormitory.getDormId());
        response.setDormNumber(dormitory.getDormNumber());
        response.setCurrentStudents(currentStudents);
        response.setTotalDeductions(totalDeductions);
        response.setTotalPoints(totalPoints);
        response.setAvgPointsPerStudent(avgPointsPerStudent);
        // 排名需要更复杂的查询，暂时设置为 null
        response.setRank(null);

        return response;
    }
}
