package com.attendance.repository;

import com.attendance.model.Class;
import com.attendance.model.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassRepository extends JpaRepository<Class, Long> {

    // Find classes by school
    List<Class> findBySchool(School school);

    // Find classes by school ID
    List<Class> findBySchoolId(Long schoolId);

    // Find active classes by school
    List<Class> findBySchoolAndIsActiveTrue(School school);

    // Find class by school, class number and academic year
    Optional<Class> findBySchoolAndClassNumberAndAcademicYear(
            School school, Integer classNumber, String academicYear
    );

    // Find all active classes
    List<Class> findByIsActiveTrue();
}