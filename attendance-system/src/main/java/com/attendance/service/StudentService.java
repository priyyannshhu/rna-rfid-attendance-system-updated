package com.attendance.service;

import com.attendance.model.Student;
import com.attendance.repository.StudentRepository;
import com.attendance.repository.ClassRepository;
import com.attendance.repository.SchoolRepository;
import com.attendance.repository.SectionRepository;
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
    private final SchoolRepository schoolRepository;
    private final ClassRepository classRepository;
    private final SectionRepository sectionRepository;

    /**
     * Create new student
     */
    @Transactional
    public Student createStudent(Student student) {
        log.info("Creating new student: {} with RFID: {}",
                student.getStudentName(), student.getRfidUid());

        // Check if RFID already exists
        if (studentRepository.existsByRfidUid(student.getRfidUid())) {
            throw new RuntimeException("RFID UID already registered: " + student.getRfidUid());
        }

        return studentRepository.save(student);
    }

    /**
     * Get all students
     */
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    /**
     * Get all active students
     */
    public List<Student> getAllActiveStudents() {
        return studentRepository.findByIsActiveTrue();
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

        // Update fee information
        existingStudent.setFeePaid(updatedStudent.getFeePaid());
        existingStudent.setFeeAmount(updatedStudent.getFeeAmount());
        existingStudent.setFeeDueDate(updatedStudent.getFeeDueDate());

        if (updatedStudent.getFeePaid() == Student.FeeStatus.YES) {
            existingStudent.setFeePaidDate(LocalDate.now());
        }

        log.info("Updated student: {} (ID: {})", existingStudent.getStudentName(), id);

        return studentRepository.save(existingStudent);
    }

    /**
     * Update fee status
     */
    @Transactional
    public Student updateFeeStatus(Long id, Student.FeeStatus feeStatus) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + id));

        student.setFeePaid(feeStatus);

        if (feeStatus == Student.FeeStatus.YES) {
            student.setFeePaidDate(LocalDate.now());
        }

        log.info("Updated fee status for student: {} to {}", student.getStudentName(), feeStatus);

        return studentRepository.save(student);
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

        log.info("Deactivated student: {} (ID: {})", student.getStudentName(), id);
    }

    /**
     * Get students by class and section
     */
    public List<Student> getStudentsByClassAndSection(Long classId, Long sectionId) {
        return studentRepository.findByClassEntityIdAndSectionId(classId, sectionId);
    }

    /**
     * Get students with unpaid fees
     */
    public List<Student> getStudentsWithUnpaidFees() {
        return studentRepository.findByFeePaidAndIsActiveTrue(Student.FeeStatus.NO);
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
     * Get count of students with unpaid fees
     */
    public long getUnpaidFeesCount() {
        return studentRepository.countByFeePaidAndIsActiveTrue(Student.FeeStatus.NO);
    }
}