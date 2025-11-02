package com.attendance.repository;

import com.attendance.model.Class;
import com.attendance.model.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {

    // Find sections by class
    List<Section> findByClassEntity(Class classEntity);

    // Find sections by class ID
    List<Section> findByClassEntityId(Long classId);

    // Find active sections by class
    List<Section> findByClassEntityAndIsActiveTrue(Class classEntity);

    // Find section by class and section name
    Optional<Section> findByClassEntityAndSectionName(Class classEntity, String sectionName);

    // Find all active sections
    List<Section> findByIsActiveTrue();
}