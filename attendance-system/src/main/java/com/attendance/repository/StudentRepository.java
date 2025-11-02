package com.attendance.repository;

import com.attendance.model.Student;
import com.attendance.model.Student.FeeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // CRITICAL: Find student by RFID UID (Used by ESP32)
    Optional<Student> findByRfidUid(String rfidUid);

    // Check if RFID UID exists
    boolean existsByRfidUid(String rfidUid);

    // Find active student by RFID UID
    Optional<Student> findByRfidUidAndIsActiveTrue(String rfidUid);

    // Find students by school
    List<Student> findBySchoolId(Long schoolId);

    // Find students by class
    List<Student> findByClassEntityId(Long classId);

    // Find students by section
    List<Student> findBySectionId(Long sectionId);

    // Find students by class and section
    List<Student> findByClassEntityIdAndSectionId(Long classId, Long sectionId);

    // Find students with unpaid fees
    List<Student> findByFeePaidAndIsActiveTrue(FeeStatus feePaid);

    // Find students with overdue fees
    @Query("SELECT s FROM Student s WHERE s.feePaid = 'NO' AND s.feeDueDate < :currentDate AND s.isActive = true")
    List<Student> findStudentsWithOverdueFees(@Param("currentDate") LocalDate currentDate);

    // Search students by name
    List<Student> findByStudentNameContainingIgnoreCaseAndIsActiveTrue(String name);

    // Find by roll number
    Optional<Student> findByRollNumber(String rollNumber);

    // Get all active students
    List<Student> findByIsActiveTrue();

    // Count students in a section
    long countBySectionId(Long sectionId);

    // Count students with unpaid fees
    long countByFeePaidAndIsActiveTrue(FeeStatus feePaid);
}