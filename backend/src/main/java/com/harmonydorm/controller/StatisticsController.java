package com.harmonydorm.controller;

import com.harmonydorm.dto.*;
import com.harmonydorm.service.StatisticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * 获取学生个人统计
     */
    @GetMapping("/student/{studentId}")
    public ApiResponse<StudentStatisticsResponse> getStudentStatistics(@PathVariable String studentId) {
        return ApiResponse.success(statisticsService.getStudentStatistics(studentId));
    }

    /**
     * 获取班级统计列表
     */
    @GetMapping("/class")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<List<ClassStatisticsResponse>> getClassStatistics(
            @RequestParam(defaultValue = "totalPoints") String orderBy) {

        return ApiResponse.success(statisticsService.getClassStatistics(orderBy));
    }

    /**
     * 获取指定班级统计
     */
    @GetMapping("/class/{class_}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<ClassStatisticsResponse> getClassStatisticsByClass(@PathVariable String class_) {
        return ApiResponse.success(statisticsService.getClassStatisticsByClass(class_));
    }

    /**
     * 获取宿舍统计列表
     */
    @GetMapping("/dormitory")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<DormitoryStatisticsResponse>> getDormitoryStatistics(
            @RequestParam(required = false) Integer floor,
            @RequestParam(defaultValue = "totalPoints") String orderBy) {

        return ApiResponse.success(statisticsService.getDormitoryStatistics(floor, orderBy));
    }

    /**
     * 获取指定宿舍统计
     */
    @GetMapping("/dormitory/{dormId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<DormitoryStatisticsResponse> getDormitoryStatisticsById(@PathVariable Integer dormId) {
        return ApiResponse.success(statisticsService.getDormitoryStatisticsById(dormId));
    }

    /**
     * 获取总体统计
     */
    @GetMapping("/overall")
    public ApiResponse<OverallStatisticsResponse> getOverallStatistics() {
        return ApiResponse.success(statisticsService.getOverallStatistics());
    }

    /**
     * 获取趋势数据
     */
    @GetMapping("/trend")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<TrendStatisticsResponse> getTrendData(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        return ApiResponse.success(statisticsService.getTrendData(startDate, endDate));
    }
}
