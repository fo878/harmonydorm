package com.harmonydorm.controller;

import com.harmonydorm.dto.ApiResponse;
import com.harmonydorm.dto.CreateDormitoryRequest;
import com.harmonydorm.dto.DormitoryStatisticsResponse;
import com.harmonydorm.dto.UpdateDormitoryRequest;
import com.harmonydorm.entity.Dormitory;
import com.harmonydorm.service.DormitoryService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dormitories")
@PreAuthorize("hasRole('ADMIN')")
public class DormitoryController {

    private final DormitoryService dormitoryService;

    public DormitoryController(DormitoryService dormitoryService) {
        this.dormitoryService = dormitoryService;
    }

    /**
     * 获取所有宿舍
     */
    @GetMapping
    public ApiResponse<List<Dormitory>> getAllDormitories(
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) String building) {

        List<Dormitory> dormitories;
        if (floor != null) {
            dormitories = dormitoryService.getDormitoriesByFloor(floor);
        } else if (building != null && !building.isEmpty()) {
            dormitories = dormitoryService.getDormitoriesByBuilding(building);
        } else {
            dormitories = dormitoryService.getAllDormitories();
        }

        return ApiResponse.success(dormitories);
    }

    /**
     * 根据ID获取宿舍
     */
    @GetMapping("/{dormId}")
    public ApiResponse<Dormitory> getDormitoryById(@PathVariable Integer dormId) {
        return ApiResponse.success(dormitoryService.getDormitoryById(dormId));
    }

    /**
     * 根据宿舍号获取宿舍
     */
    @GetMapping("/number/{dormNumber}")
    public ApiResponse<Dormitory> getDormitoryByNumber(@PathVariable String dormNumber) {
        return ApiResponse.success(dormitoryService.getDormitoryByNumber(dormNumber));
    }

    /**
     * 获取宿舍统计信息
     */
    @GetMapping("/{dormId}/statistics")
    public ApiResponse<DormitoryStatisticsResponse> getDormitoryStatistics(@PathVariable Integer dormId) {
        return ApiResponse.success(dormitoryService.getDormitoryStatistics(dormId));
    }

    /**
     * 创建宿舍
     */
    @PostMapping
    public ApiResponse<Dormitory> createDormitory(@Valid @RequestBody CreateDormitoryRequest request) {
        Dormitory dormitory = dormitoryService.createDormitory(request);
        return ApiResponse.success("宿舍创建成功", dormitory);
    }

    /**
     * 批量创建宿舍
     */
    @PostMapping("/batch")
    public ApiResponse<List<Dormitory>> batchCreateDormitories(
            @Valid @RequestBody List<CreateDormitoryRequest> requests) {

        List<Dormitory> dormitories = dormitoryService.batchCreateDormitories(requests);
        return ApiResponse.success("批量创建成功，共创建 " + dormitories.size() + " 间宿舍", dormitories);
    }

    /**
     * 更新宿舍
     */
    @PutMapping("/{dormId}")
    public ApiResponse<Dormitory> updateDormitory(
            @PathVariable Integer dormId,
            @Valid @RequestBody UpdateDormitoryRequest request) {

        Dormitory dormitory = dormitoryService.updateDormitory(dormId, request);
        return ApiResponse.success("宿舍信息更新成功", dormitory);
    }

    /**
     * 删除宿舍
     */
    @DeleteMapping("/{dormId}")
    public ApiResponse<Void> deleteDormitory(@PathVariable Integer dormId) {
        dormitoryService.deleteDormitory(dormId);
        return ApiResponse.success("宿舍删除成功", null);
    }
}
