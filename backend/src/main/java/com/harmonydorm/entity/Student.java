package com.harmonydorm.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "student")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student extends BaseEntity {

    @Id
    @Column(name = "student_id", nullable = false, length = 50)
    private String studentId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "class_", nullable = false, length = 50)
    private String class_;

    @Column(name = "dorm_id")
    private Integer dormId;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "role", length = 20, nullable = false)
    private String role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dorm_id", insertable = false, updatable = false)
    @JsonIgnore
    private Dormitory dormitory;

    @JsonIgnore
    @Column(name = "password", length = 255)
    private String password;

    @Column(name = "is_active")
    private Boolean isActive = true;
}
