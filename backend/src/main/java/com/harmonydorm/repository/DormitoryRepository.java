package com.harmonydorm.repository;

import com.harmonydorm.entity.Dormitory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DormitoryRepository extends JpaRepository<Dormitory, Integer> {

    Optional<Dormitory> findByDormNumber(String dormNumber);

    List<Dormitory> findByFloor(Integer floor);

    List<Dormitory> findByBuilding(String building);

    boolean existsByDormNumber(String dormNumber);
}
