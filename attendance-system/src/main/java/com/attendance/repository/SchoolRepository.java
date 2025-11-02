package com.attendance.repository;

import com.attendance.model.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolRepository extends JpaRepository<School, Long> {

    // Find school by code
    Optional<School> findBySchoolCode(String schoolCode);

    // Find school by name
    Optional<School> findBySchoolName(String schoolName);

    // Find all active schools
    List<School> findByIsActiveTrue();

    // Check if school code exists
    boolean existsBySchoolCode(String schoolCode);

    // Check if school name exists
    boolean existsBySchoolName(String schoolName);
}