package com.attendance.controller;

import com.attendance.model.School;
import com.attendance.model.Class;
import com.attendance.model.Section;
import com.attendance.service.SchoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schools")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class SchoolController {

    private final SchoolService schoolService;

    // ============================================
    // SCHOOL ENDPOINTS
    // ============================================

    /**
     * Create new school
     * POST /api/schools
     */
    @PostMapping
    public ResponseEntity<School> createSchool(@RequestBody School school) {
        log.info("Creating new school: {}", school.getSchoolName());
        try {
            School created = schoolService.createSchool(school);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            log.error("Error creating school: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    /**
     * Get all schools
     * GET /api/schools
     */
    @GetMapping
    public ResponseEntity<List<School>> getAllSchools() {
        log.info("Fetching all schools");
        List<School> schools = schoolService.getAllActiveSchools();
        return ResponseEntity.ok(schools);
    }

    /**
     * Get school by ID
     * GET /api/schools/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<School> getSchoolById(@PathVariable Long id) {
        log.info("Fetching school with ID: {}", id);
        return schoolService.getSchoolById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get school by code
     * GET /api/schools/code/{code}
     */
    @GetMapping("/code/{code}")
    public ResponseEntity<School> getSchoolByCode(@PathVariable String code) {
        log.info("Fetching school with code: {}", code);
        return schoolService.getSchoolByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update school
     * PUT /api/schools/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<School> updateSchool(
            @PathVariable Long id,
            @RequestBody School school) {
        log.info("Updating school with ID: {}", id);
        try {
            School updated = schoolService.updateSchool(id, school);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("Error updating school: ", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete school (soft delete)
     * DELETE /api/schools/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchool(@PathVariable Long id) {
        log.info("Deleting school with ID: {}", id);
        try {
            schoolService.deleteSchool(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Error deleting school: ", e);
            return ResponseEntity.notFound().build();
        }
    }

    // ============================================
    // CLASS ENDPOINTS
    // ============================================

    /**
     * Add class to school
     * POST /api/schools/{schoolId}/classes
     */
    @PostMapping("/{schoolId}/classes")
    public ResponseEntity<Class> addClassToSchool(
            @PathVariable Long schoolId,
            @RequestBody Class classEntity) {
        log.info("Adding class to school ID: {}", schoolId);
        try {
            Class created = schoolService.addClassToSchool(schoolId, classEntity);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            log.error("Error adding class: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    /**
     * Get all classes for a school
     * GET /api/schools/{schoolId}/classes
     */
    @GetMapping("/{schoolId}/classes")
    public ResponseEntity<List<Class>> getClassesBySchool(@PathVariable Long schoolId) {
        log.info("Fetching classes for school ID: {}", schoolId);
        List<Class> classes = schoolService.getClassesBySchool(schoolId);
        return ResponseEntity.ok(classes);
    }

    /**
     * Get class by ID
     * GET /api/schools/classes/{classId}
     */
    @GetMapping("/classes/{classId}")
    public ResponseEntity<Class> getClassById(@PathVariable Long classId) {
        log.info("Fetching class with ID: {}", classId);
        return schoolService.getClassById(classId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update class
     * PUT /api/schools/classes/{classId}
     */
    @PutMapping("/classes/{classId}")
    public ResponseEntity<Class> updateClass(
            @PathVariable Long classId,
            @RequestBody Class classEntity) {
        log.info("Updating class with ID: {}", classId);
        try {
            Class updated = schoolService.updateClass(classId, classEntity);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("Error updating class: ", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete class
     * DELETE /api/schools/classes/{classId}
     */
    @DeleteMapping("/classes/{classId}")
    public ResponseEntity<Void> deleteClass(@PathVariable Long classId) {
        log.info("Deleting class with ID: {}", classId);
        try {
            schoolService.deleteClass(classId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Error deleting class: ", e);
            return ResponseEntity.notFound().build();
        }
    }

    // ============================================
    // SECTION ENDPOINTS
    // ============================================

    /**
     * Add section to class
     * POST /api/schools/classes/{classId}/sections
     */
    @PostMapping("/classes/{classId}/sections")
    public ResponseEntity<Section> addSectionToClass(
            @PathVariable Long classId,
            @RequestBody Section section) {
        log.info("Adding section to class ID: {}", classId);
        try {
            Section created = schoolService.addSectionToClass(classId, section);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            log.error("Error adding section: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    /**
     * Get all sections for a class
     * GET /api/schools/classes/{classId}/sections
     */
    @GetMapping("/classes/{classId}/sections")
    public ResponseEntity<List<Section>> getSectionsByClass(@PathVariable Long classId) {
        log.info("Fetching sections for class ID: {}", classId);
        List<Section> sections = schoolService.getSectionsByClass(classId);
        return ResponseEntity.ok(sections);
    }

    /**
     * Get section by ID
     * GET /api/schools/sections/{sectionId}
     */
    @GetMapping("/sections/{sectionId}")
    public ResponseEntity<Section> getSectionById(@PathVariable Long sectionId) {
        log.info("Fetching section with ID: {}", sectionId);
        return schoolService.getSectionById(sectionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update section
     * PUT /api/schools/sections/{sectionId}
     */
    @PutMapping("/sections/{sectionId}")
    public ResponseEntity<Section> updateSection(
            @PathVariable Long sectionId,
            @RequestBody Section section) {
        log.info("Updating section with ID: {}", sectionId);
        try {
            Section updated = schoolService.updateSection(sectionId, section);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("Error updating section: ", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete section
     * DELETE /api/schools/sections/{sectionId}
     */
    @DeleteMapping("/sections/{sectionId}")
    public ResponseEntity<Void> deleteSection(@PathVariable Long sectionId) {
        log.info("Deleting section with ID: {}", sectionId);
        try {
            schoolService.deleteSection(sectionId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Error deleting section: ", e);
            return ResponseEntity.notFound().build();
        }
    }
}