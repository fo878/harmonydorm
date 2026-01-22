package com.harmonydorm.repository;

import com.harmonydorm.dto.RuleStatistics;
import com.harmonydorm.entity.DeductionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DeductionRecordRepository extends JpaRepository<DeductionRecord, Integer> {

    List<DeductionRecord> findByStudentIdOrderByDeductionDateDesc(String studentId);

    Page<DeductionRecord> findByStudentIdOrderByDeductionDateDesc(String studentId, Pageable pageable);

    List<DeductionRecord> findByStudentIdAndDeductionDateBetween(
            String studentId, LocalDate startDate, LocalDate endDate
    );

    List<DeductionRecord> findByDeductionDate(LocalDate date);

    List<DeductionRecord> findByDeductionDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT COALESCE(SUM(dr.points), 0) FROM DeductionRecord dr WHERE dr.studentId = :studentId")
    Long sumPointsByStudentId(@Param("studentId") String studentId);

    Long countByStudentId(String studentId);

    Long countByDeductionDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT new com.harmonydorm.dto.RuleStatistics(d.rule.itemName, COUNT(d)) FROM DeductionRecord d WHERE d.deductionDate = :date GROUP BY d.rule.itemName")
    List<RuleStatistics> countByRuleGroupByDate(@Param("date") LocalDate date);
}
