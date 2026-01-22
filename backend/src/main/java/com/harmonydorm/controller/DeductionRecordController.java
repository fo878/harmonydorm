package com.harmonydorm.controller;

import com.harmonydorm.dto.ApiResponse;
import com.harmonydorm.dto.CreateRecordRequest;
import com.harmonydorm.dto.TodayStatisticsResponse;
import com.harmonydorm.dto.UpdateRecordRequest;
import com.harmonydorm.entity.DeductionRecord;
import com.harmonydorm.service.DeductionRecordService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/records")
public class DeductionRecordController {

    private final DeductionRecordService recordService;

    public DeductionRecordController(DeductionRecordService recordService) {
        this.recordService = recordService;
    }

    /**
     * 创建扣分记录
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<DeductionRecord> createRecord(
            @Valid @RequestBody CreateRecordRequest request,
            Authentication authentication) {

        String recorderId = authentication.getName();
        DeductionRecord record = recordService.createRecord(request, recorderId);
        return ApiResponse.success("扣分记录创建成功", record);
    }

    /**
     * 批量创建扣分记录
     */
    @PostMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<List<DeductionRecord>> batchCreateRecords(
            @Valid @RequestBody List<CreateRecordRequest> requests,
            Authentication authentication) {

        String recorderId = authentication.getName();
        List<DeductionRecord> records = recordService.batchCreateRecords(requests, recorderId);
        return ApiResponse.success("批量创建成功，共创建 " + records.size() + " 条记录", records);
    }

    /**
     * 根据ID获取记录
     */
    @GetMapping("/{recordId}")
    public ApiResponse<DeductionRecord> getRecordById(@PathVariable Integer recordId) {
        return ApiResponse.success(recordService.getRecordById(recordId));
    }

    /**
     * 获取学生扣分记录（分页）
     */
    @GetMapping("/student/{studentId}")
    public ApiResponse<Page<DeductionRecord>> getStudentRecords(
            @PathVariable String studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("deductionDate").descending());
        Page<DeductionRecord> records = recordService.getStudentRecords(studentId, pageable);
        return ApiResponse.success(records);
    }

    /**
     * 按日期查询记录
     */
    @GetMapping("/date/{date}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<List<DeductionRecord>> getRecordsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return ApiResponse.success(recordService.getRecordsByDate(date));
    }

    /**
     * 按日期范围查询记录
     */
    @GetMapping("/range")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<List<DeductionRecord>> getRecordsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        return ApiResponse.success(recordService.getRecordsByDateRange(startDate, endDate));
    }

    /**
     * 获取今日统计
     */
    @GetMapping("/today")
    public ApiResponse<TodayStatisticsResponse> getTodayStatistics() {
        return ApiResponse.success(recordService.getTodayStatistics());
    }

    /**
     * 更新记录（仅管理员）
     */
    @PutMapping("/{recordId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<DeductionRecord> updateRecord(
            @PathVariable Integer recordId,
            @Valid @RequestBody UpdateRecordRequest request) {

        DeductionRecord record = recordService.updateRecord(recordId, request);
        return ApiResponse.success("记录更新成功", record);
    }

    /**
     * 删除记录（仅管理员）
     */
    @DeleteMapping("/{recordId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteRecord(@PathVariable Integer recordId) {
        recordService.deleteRecord(recordId);
        return ApiResponse.success("记录删除成功", null);
    }
}
