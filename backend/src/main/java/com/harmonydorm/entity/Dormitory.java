package com.harmonydorm.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "dormitory")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dormitory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dorm_id")
    private Integer dormId;

    @Column(name = "dorm_number", nullable = false, length = 50)
    private String dormNumber;

    @Column(name = "floor", nullable = false)
    private Integer floor;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "building", length = 50)
    private String building;
}
