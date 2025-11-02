package com.attendance.repository;

import com.attendance.model.AttendanceRecord;
import com.attendance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<AttendanceRecord, Long> {

    // CRITICAL: Check if student already marked attendance today
    boolean existsByStudentAndAttendanceDate(Student student, LocalDate date);

    // Find attendance by student and date
    Optional<AttendanceRecord> findByStudentAndAttendanceDate(Student student, LocalDate date);

    // Find today's attendance
    List<AttendanceRecord> findByAttendanceDate(LocalDate date);

    // Find attendance by date range
    List<AttendanceRecord> findByAttendanceDateBetween(LocalDate startDate, LocalDate endDate);

    // Find student's attendance history
    List<AttendanceRecord> findByStudentIdOrderByAttendanceDateDesc(Long studentId);

    // Find student's attendance for date range
    List<AttendanceRecord> findByStudentIdAndAttendanceDateBetween(
            Long studentId, LocalDate startDate, LocalDate endDate
    );

    // Count today's attendance
    long countByAttendanceDate(LocalDate date);

    // Get today's attendance for a school
    @Query("SELECT a FROM AttendanceRecord a " +
            "JOIN a.student s " +
            "WHERE s.school.id = :schoolId AND a.attendanceDate = :date")
    List<AttendanceRecord> findTodaysAttendanceBySchool(
            @Param("schoolId") Long schoolId,
            @Param("date") LocalDate date
    );

    // Get attendance by class and date
    @Query("SELECT a FROM AttendanceRecord a " +
            "JOIN a.student s " +
            "WHERE s.classEntity.id = :classId AND a.attendanceDate = :date")
    List<AttendanceRecord> findAttendanceByClassAndDate(
            @Param("classId") Long classId,
            @Param("date") LocalDate date
    );

    // Get attendance percentage for student
    @Query("SELECT COUNT(a) FROM AttendanceRecord a " +
            "WHERE a.student.id = :studentId " +
            "AND a.attendanceDate BETWEEN :startDate AND :endDate " +
            "AND a.status = 'PRESENT'")
    long countPresentDays(
            @Param("studentId") Long studentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}