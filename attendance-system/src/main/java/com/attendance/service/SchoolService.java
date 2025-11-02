package com.attendance.service;

import com.attendance.model.School;
import com.attendance.model.Class;
import com.attendance.model.Section;
import com.attendance.repository.SchoolRepository;
import com.attendance.repository.ClassRepository;
import com.attendance.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchoolService {

    private final SchoolRepository schoolRepository;
    private final ClassRepository classRepository;
    private final SectionRepository sectionRepository;

    /**
     * Create new school
     */
    @Transactional
    public School createSchool(School school) {
        log.info("Creating new school: {}", school.getSchoolName());

        // Check if school code already exists
        if (schoolRepository.existsBySchoolCode(school.getSchoolCode())) {
            throw new RuntimeException("School code already exists: " + school.getSchoolCode());
        }

        // Check if school name already exists
        if (schoolRepository.existsBySchoolName(school.getSchoolName())) {
            throw new RuntimeException("School name already exists: " + school.getSchoolName());
        }

        return schoolRepository.save(school);
    }

    /**
     * Get all schools
     */
    public List<School> getAllSchools() {
        return schoolRepository.findAll();
    }

    /**
     * Get all active schools
     */
    public List<School> getAllActiveSchools() {
        return schoolRepository.findByIsActiveTrue();
    }

    /**
     * Get school by ID
     */
    public Optional<School> getSchoolById(Long id) {
        return schoolRepository.findById(id);
    }

    /**
     * Get school by code
     */
    public Optional<School> getSchoolByCode(String schoolCode) {
        return schoolRepository.findBySchoolCode(schoolCode);
    }

    /**
     * Update school
     */
    @Transactional
    public School updateSchool(Long id, School updatedSchool) {
        School existingSchool = schoolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("School not found with ID: " + id));

        existingSchool.setSchoolName(updatedSchool.getSchoolName());
        existingSchool.setAddress(updatedSchool.getAddress());
        existingSchool.setPhone(updatedSchool.getPhone());
        existingSchool.setEmail(updatedSchool.getEmail());
        existingSchool.setPrincipalName(updatedSchool.getPrincipalName());
        existingSchool.setIsActive(updatedSchool.getIsActive());

        log.info("Updated school: {} (ID: {})", existingSchool.getSchoolName(), id);

        return schoolRepository.save(existingSchool);
    }

    /**
     * Delete school (soft delete)
     */
    @Transactional
    public void deleteSchool(Long id) {
        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("School not found with ID: " + id));

        school.setIsActive(false);
        schoolRepository.save(school);

        log.info("Deactivated school: {} (ID: {})", school.getSchoolName(), id);
    }

    // ============================================
    // CLASS MANAGEMENT
    // ============================================

    /**
     * Add class to school
     */
    @Transactional
    public Class addClassToSchool(Long schoolId, Class classEntity) {
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new RuntimeException("School not found with ID: " + schoolId));

        classEntity.setSchool(school);

        log.info("Adding class {} to school: {}", classEntity.getClassName(), school.getSchoolName());

        return classRepository.save(classEntity);
    }

    /**
     * Get all classes for a school
     */
    public List<Class> getClassesBySchool(Long schoolId) {
        return classRepository.findBySchoolId(schoolId);
    }

    /**
     * Get class by ID
     */
    public Optional<Class> getClassById(Long classId) {
        return classRepository.findById(classId);
    }

    /**
     * Update class
     */
    @Transactional
    public Class updateClass(Long classId, Class updatedClass) {
        Class existingClass = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found with ID: " + classId));

        existingClass.setClassName(updatedClass.getClassName());
        existingClass.setClassNumber(updatedClass.getClassNumber());
        existingClass.setAcademicYear(updatedClass.getAcademicYear());
        existingClass.setIsActive(updatedClass.getIsActive());

        return classRepository.save(existingClass);
    }

    /**
     * Delete class
     */
    @Transactional
    public void deleteClass(Long classId) {
        Class classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found with ID: " + classId));

        classEntity.setIsActive(false);
        classRepository.save(classEntity);

        log.info("Deactivated class: {}", classEntity.getClassName());
    }

    // ============================================
    // SECTION MANAGEMENT
    // ============================================

    /**
     * Add section to class
     */
    @Transactional
    public Section addSectionToClass(Long classId, Section section) {
        Class classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found with ID: " + classId));

        section.setClassEntity(classEntity);

        log.info("Adding section {} to class: {}", section.getSectionName(), classEntity.getClassName());

        return sectionRepository.save(section);
    }

    /**
     * Get all sections for a class
     */
    public List<Section> getSectionsByClass(Long classId) {
        return sectionRepository.findByClassEntityId(classId);
    }

    /**
     * Get section by ID
     */
    public Optional<Section> getSectionById(Long sectionId) {
        return sectionRepository.findById(sectionId);
    }

    /**
     * Update section
     */
    @Transactional
    public Section updateSection(Long sectionId, Section updatedSection) {
        Section existingSection = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new RuntimeException("Section not found with ID: " + sectionId));

        existingSection.setSectionName(updatedSection.getSectionName());
        existingSection.setClassTeacher(updatedSection.getClassTeacher());
        existingSection.setMaxStudents(updatedSection.getMaxStudents());
        existingSection.setRoomNumber(updatedSection.getRoomNumber());
        existingSection.setIsActive(updatedSection.getIsActive());

        return sectionRepository.save(existingSection);
    }

    /**
     * Delete section
     */
    @Transactional
    public void deleteSection(Long sectionId) {
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new RuntimeException("Section not found with ID: " + sectionId));

        section.setIsActive(false);
        sectionRepository.save(section);

        log.info("Deactivated section: {}", section.getSectionName());
    }
}