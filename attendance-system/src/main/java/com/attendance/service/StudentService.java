// ============================================
// StudentService.java - ENHANCED
// Location: src/main/java/com/attendance/service/StudentService.java
// ============================================
package com.attendance.service;

import com.attendance.model.Student;
import com.attendance.model.Student.FeeStatus;
import com.attendance.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {

    private final StudentRepository studentRepository;

    /**
     * Create new student
     */
    @Transactional
    public Student createStudent(Student student) {
        log.info("Creating new student: {}", student.getStudentName());

        // Validate RFID UID uniqueness
        if (studentRepository.existsByRfidUid(student.getRfidUid())) {
            throw new RuntimeException("RFID UID already exists: " + student.getRfidUid());
        }

        // Set default values
        if (student.getIsActive() == null) {
            student.setIsActive(true);
        }
        if (student.getAdmissionDate() == null) {
            student.setAdmissionDate(LocalDate.now());
        }

        Student saved = studentRepository.save(student);
        log.info("Student created successfully: ID={}, Name={}, School={}", 
                saved.getId(), 
                saved.getStudentName(), 
                saved.getSchool().getSchoolName());

        return saved;
    }

    /**
     * Get all active students (all schools)
     */
    public List<Student> getAllActiveStudents() {
        return studentRepository.findByIsActiveTrue();
    }

    /**
     * 🔥 NEW: Get students by school
     */
    public List<Student> getStudentsBySchool(Long schoolId) {
        log.info("Fetching students for school ID: {}", schoolId);
        return studentRepository.findBySchoolIdAndIsActiveTrue(schoolId);
    }

    /**
     * Get student by ID
     */
    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    /**
     * Get student by RFID UID
     */
    public Optional<Student> getStudentByRfidUid(String rfidUid) {
        return studentRepository.findByRfidUid(rfidUid);
    }

    /**
     * Update student
     */
    @Transactional
    public Student updateStudent(Long id, Student updatedStudent) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + id));

        // Update fields
        existingStudent.setStudentName(updatedStudent.getStudentName());
        existingStudent.setRollNumber(updatedStudent.getRollNumber());
        existingStudent.setDateOfBirth(updatedStudent.getDateOfBirth());
        existingStudent.setGender(updatedStudent.getGender());
        existingStudent.setPhone(updatedStudent.getPhone());
        existingStudent.setParentPhone(updatedStudent.getParentPhone());
        existingStudent.setEmail(updatedStudent.getEmail());
        existingStudent.setAddress(updatedStudent.getAddress());
        
        // Update academic info
        if (updatedStudent.getSchool() != null) {
            existingStudent.setSchool(updatedStudent.getSchool());
        }
        if (updatedStudent.getClassEntity() != null) {
            existingStudent.setClassEntity(updatedStudent.getClassEntity());
        }
        if (updatedStudent.getSection() != null) {
            existingStudent.setSection(updatedStudent.getSection());
        }

        // Update fee info
        existingStudent.setFeePaid(updatedStudent.getFeePaid());
        existingStudent.setFeeAmount(updatedStudent.getFeeAmount());
        existingStudent.setFeePaidDate(updatedStudent.getFeePaidDate());
        existingStudent.setFeeDueDate(updatedStudent.getFeeDueDate());

        Student saved = studentRepository.save(existingStudent);
        log.info("Student updated: ID={}, Name={}", saved.getId(), saved.getStudentName());

        return saved;
    }

    /**
     * Update fee status
     */
    @Transactional
    public Student updateFeeStatus(Long id, FeeStatus feeStatus) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + id));

        FeeStatus oldStatus = student.getFeePaid();
        student.setFeePaid(feeStatus);

        if (feeStatus == FeeStatus.YES) {
            student.setFeePaidDate(LocalDate.now());
        }

        Student saved = studentRepository.save(student);
        log.info("Fee status updated for student {}: {} -> {}", 
                student.getStudentName(), oldStatus, feeStatus);

        return saved;
    }

    /**
     * Delete student (soft delete)
     */
    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + id));

        student.setIsActive(false);
        studentRepository.save(student);

        log.info("Student soft deleted: ID={}, Name={}", id, student.getStudentName());
    }

    /**
     * Get students by class and section
     */
    public List<Student> getStudentsByClassAndSection(Long classId, Long sectionId) {
        return studentRepository.findByClassEntityIdAndSectionIdAndIsActiveTrue(classId, sectionId);
    }

    /**
     * Get students with unpaid fees (all schools)
     */
    public List<Student> getStudentsWithUnpaidFees() {
        return studentRepository.findByFeePaidAndIsActiveTrue(FeeStatus.NO);
    }

    /**
     * 🔥 NEW: Get students with unpaid fees by school
     */
    public List<Student> getStudentsWithUnpaidFeesBySchool(Long schoolId) {
        log.info("Fetching unpaid fees for school: {}", schoolId);
        return studentRepository.findBySchoolIdAndFeePaidAndIsActiveTrue(schoolId, FeeStatus.NO);
    }

    /**
     * Get students with overdue fees
     */
    public List<Student> getStudentsWithOverdueFees() {
        return studentRepository.findStudentsWithOverdueFees(LocalDate.now());
    }

    /**
     * Search students by name
     */
    public List<Student> searchStudentsByName(String name) {
        return studentRepository.findByStudentNameContainingIgnoreCaseAndIsActiveTrue(name);
    }

    /**
     * Get unpaid fees count
     */
    public long getUnpaidFeesCount() {
        return studentRepository.countByFeePaidAndIsActiveTrue(FeeStatus.NO);
    }

    /**
     * 🔥 NEW: Get unpaid fees count by school
     */
    public long getUnpaidFeesCountBySchool(Long schoolId) {
        return studentRepository.countBySchoolIdAndFeePaidAndIsActiveTrue(schoolId, FeeStatus.NO);
    }

    /**
     * 🔥 NEW: Get total students count by school
     */
    public long getTotalStudentsBySchool(Long schoolId) {
        return studentRepository.countBySchoolIdAndIsActiveTrue(schoolId);
    }

    /**
     * 🔥 NEW: Get students by class
     */
    public List<Student> getStudentsByClass(Long classId) {
        return studentRepository.findByClassEntityIdAndIsActiveTrue(classId);
    }

    /**
     * 🔥 NEW: Get students by section
     */
    public List<Student> getStudentsBySection(Long sectionId) {
        return studentRepository.findBySectionIdAndIsActiveTrue(sectionId);
    }
}