package com.harmonydorm.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "deduction_record")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeductionRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Integer recordId;

    @Column(name = "student_id", nullable = false, length = 50)
    private String studentId;

    @Column(name = "rule_id", nullable = false)
    private Integer ruleId;

    @Column(name = "deduction_date", nullable = false)
    private LocalDate deductionDate;

    @Column(name = "points", nullable = false)
    private Integer points;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "recorder_id", length = 50)
    private String recorderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", insertable = false, updatable = false)
    @JsonIgnore
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", insertable = false, updatable = false)
    @JsonIgnore
    private DeductionRule rule;
}
