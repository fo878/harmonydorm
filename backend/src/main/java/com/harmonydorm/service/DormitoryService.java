package com.harmonydorm.service;

import com.harmonydorm.dto.CreateDormitoryRequest;
import com.harmonydorm.dto.DormitoryStatisticsResponse;
import com.harmonydorm.dto.UpdateDormitoryRequest;
import com.harmonydorm.entity.Dormitory;

import java.util.List;

public interface DormitoryService {

    Dormitory createDormitory(CreateDormitoryRequest request);

    List<Dormitory> batchCreateDormitories(List<CreateDormitoryRequest> requests);

    Dormitory updateDormitory(Integer dormId, UpdateDormitoryRequest request);

    void deleteDormitory(Integer dormId);

    Dormitory getDormitoryById(Integer dormId);

    List<Dormitory> getAllDormitories();

    List<Dormitory> getDormitoriesByFloor(Integer floor);

    List<Dormitory> getDormitoriesByBuilding(String building);

    Dormitory getDormitoryByNumber(String dormNumber);

    DormitoryStatisticsResponse getDormitoryStatistics(Integer dormId);
}
