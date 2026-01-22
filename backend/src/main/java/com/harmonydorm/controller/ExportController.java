package com.harmonydorm.controller;

import com.harmonydorm.service.ExportService;
import com.harmonydorm.utils.ExcelUtil;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/export")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    /**
     * 导出班级统计
     */
    @GetMapping("/class-stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportClassStatistics(
            @RequestParam(required = false) String classes) throws IOException {

        List<String> classList = null;
        if (classes != null && !classes.isEmpty()) {
            classList = Arrays.asList(classes.split(","));
        }

        byte[] data = exportService.exportClassStatistics(classList);
        String filename = ExcelUtil.generateFileName("班级统计", "xlsx");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", filename);

        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }

    /**
     * 导出学生扣分记录
     */
    @GetMapping("/student-records/{studentId}")
    public ResponseEntity<byte[]> exportStudentRecords(
            @PathVariable String studentId,
            Authentication authentication) throws IOException {

        // 学生只能导出自己的记录
        String currentUserId = authentication.getName();
        if (!currentUserId.equals(studentId) &&
            !authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).build();
        }

        byte[] data = exportService.exportStudentRecords(studentId);
        String filename = ExcelUtil.generateFileName("学生扣分记录_" + studentId, "xlsx");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", filename);

        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }

    /**
     * 导出宿舍统计
     */
    @GetMapping("/dorm-stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportDormitoryStatistics(
            @RequestParam(required = false) Integer floor) throws IOException {

        byte[] data = exportService.exportDormitoryStatistics(floor);
        String filename = ExcelUtil.generateFileName("宿舍统计", "xlsx");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", filename);

        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }

    /**
     * 导出日期范围记录
     */
    @GetMapping("/records")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportRecordsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) throws IOException {

        byte[] data = exportService.exportRecordsByDateRange(startDate, endDate);
        String filename = ExcelUtil.generateFileName("扣分记录", "xlsx");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", filename);

        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }
}
