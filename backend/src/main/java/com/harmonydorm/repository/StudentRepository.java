package com.harmonydorm.repository;

import com.harmonydorm.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, String> {

    @Query("SELECT s FROM Student s WHERE s.class_ = :class_")
    List<Student> findByClass_(@Param("class_") String class_);

    List<Student> findByDormId(Integer dormId);

    List<Student> findByRole(String role);

    Page<Student> findAllByRole(String role, Pageable pageable);

    Optional<Student> findByStudentIdAndPassword(String studentId, String password);

    Optional<Student> findByStudentId(String studentId);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.class_ = :class_")
    Long countByClass_(@Param("class_") String class_);

    boolean existsByStudentId(String studentId);
}
