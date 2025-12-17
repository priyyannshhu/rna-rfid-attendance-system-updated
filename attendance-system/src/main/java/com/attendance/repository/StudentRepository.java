// ============================================
// StudentRepository.java - ENHANCED
// Location: src/main/java/com/attendance/repository/StudentRepository.java
// ============================================
package com.attendance.repository;

import com.attendance.model.Student;
import com.attendance.model.Student.FeeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // ============================================
    // EXISTING METHODS (Keep these)
    // ============================================

    // Find student by RFID UID
    Optional<Student> findByRfidUid(String rfidUid);

    // Check if RFID UID exists
    boolean existsByRfidUid(String rfidUid);

    // Find active student by RFID UID
    Optional<Student> findByRfidUidAndIsActiveTrue(String rfidUid);

    // Get all active students
    List<Student> findByIsActiveTrue();

    // Find students with unpaid fees
    List<Student> findByFeePaidAndIsActiveTrue(FeeStatus feePaid);

    // Find students with overdue fees
    @Query("SELECT s FROM Student s WHERE s.feePaid = 'NO' AND s.feeDueDate < :currentDate AND s.isActive = true")
    List<Student> findStudentsWithOverdueFees(@Param("currentDate") LocalDate currentDate);

    // Search students by name
    List<Student> findByStudentNameContainingIgnoreCaseAndIsActiveTrue(String name);

    // Find by roll number
    Optional<Student> findByRollNumber(String rollNumber);

    // Count students with unpaid fees
    long countByFeePaidAndIsActiveTrue(FeeStatus feePaid);

    // ============================================
    // 🔥 NEW METHODS - School-Based Filtering
    // ============================================

    // Find students by school
    List<Student> findBySchoolId(Long schoolId);

    // Find active students by school
    List<Student> findBySchoolIdAndIsActiveTrue(Long schoolId);

    // Find students with unpaid fees by school
    List<Student> findBySchoolIdAndFeePaidAndIsActiveTrue(Long schoolId, FeeStatus feePaid);

    // Count students with unpaid fees by school
    long countBySchoolIdAndFeePaidAndIsActiveTrue(Long schoolId, FeeStatus feePaid);

    // Count total students by school
    long countBySchoolIdAndIsActiveTrue(Long schoolId);

    // ============================================
    // 🔥 NEW METHODS - Class & Section Filtering
    // ============================================

    // Find students by class
    List<Student> findByClassEntityId(Long classId);

    // Find active students by class
    List<Student> findByClassEntityIdAndIsActiveTrue(Long classId);

    // Find students by section
    List<Student> findBySectionId(Long sectionId);

    // Find active students by section
    List<Student> findBySectionIdAndIsActiveTrue(Long sectionId);

    // Find students by class and section
    List<Student> findByClassEntityIdAndSectionId(Long classId, Long sectionId);

    // Find active students by class and section
    List<Student> findByClassEntityIdAndSectionIdAndIsActiveTrue(Long classId, Long sectionId);

    // Count students in a class
    long countByClassEntityIdAndIsActiveTrue(Long classId);

    // Count students in a section
    long countBySectionIdAndIsActiveTrue(Long sectionId);

    // ============================================
    // 🔥 NEW METHODS - Advanced Queries
    // ============================================

    // Find students by school and class
    @Query("SELECT s FROM Student s WHERE s.school.id = :schoolId AND s.classEntity.id = :classId AND s.isActive = true")
    List<Student> findBySchoolAndClass(@Param("schoolId") Long schoolId, @Param("classId") Long classId);

    // Find students by school, class and section
    @Query("SELECT s FROM Student s WHERE s.school.id = :schoolId " +
           "AND s.classEntity.id = :classId " +
           "AND s.section.id = :sectionId " +
           "AND s.isActive = true")
    List<Student> findBySchoolClassAndSection(
            @Param("schoolId") Long schoolId,
            @Param("classId") Long classId,
            @Param("sectionId") Long sectionId
    );

    // Search students by name within a school
    @Query("SELECT s FROM Student s WHERE s.school.id = :schoolId " +
           "AND LOWER(s.studentName) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "AND s.isActive = true")
    List<Student> searchByNameInSchool(@Param("schoolId") Long schoolId, @Param("name") String name);

    // Get students with overdue fees by school
    @Query("SELECT s FROM Student s WHERE s.school.id = :schoolId " +
           "AND s.feePaid = 'NO' " +
           "AND s.feeDueDate < :currentDate " +
           "AND s.isActive = true")
    List<Student> findOverdueFeesBySchool(
            @Param("schoolId") Long schoolId,
            @Param("currentDate") LocalDate currentDate
    );

    // Get class-wise student count for a school
    @Query("SELECT c.className, COUNT(s) FROM Student s " +
           "JOIN s.classEntity c " +
           "WHERE s.school.id = :schoolId AND s.isActive = true " +
           "GROUP BY c.className " +
           "ORDER BY c.classNumber")
    List<Object[]> getClassWiseStudentCount(@Param("schoolId") Long schoolId);

    // Get section-wise student count for a class
    @Query("SELECT sec.sectionName, COUNT(s) FROM Student s " +
           "JOIN s.section sec " +
           "WHERE s.classEntity.id = :classId AND s.isActive = true " +
           "GROUP BY sec.sectionName " +
           "ORDER BY sec.sectionName")
    List<Object[]> getSectionWiseStudentCount(@Param("classId") Long classId);

    // Get fee statistics for school
    @Query("SELECT new map(" +
           "COUNT(s) as totalStudents, " +
           "SUM(CASE WHEN s.feePaid = 'YES' THEN 1 ELSE 0 END) as paidCount, " +
           "SUM(CASE WHEN s.feePaid = 'NO' THEN 1 ELSE 0 END) as unpaidCount, " +
           "SUM(CASE WHEN s.feePaid = 'NO' THEN s.feeAmount ELSE 0 END) as totalOutstanding) " +
           "FROM Student s " +
           "WHERE s.school.id = :schoolId AND s.isActive = true")
    Map<String, Object> getSchoolFeeStatistics(@Param("schoolId") Long schoolId);
}