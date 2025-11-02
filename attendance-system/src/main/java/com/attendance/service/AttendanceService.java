package com.attendance.service;

import com.attendance.model.AttendanceRecord;
import com.attendance.model.Student;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;

    /**
     * MAIN METHOD - Called when ESP32 scans RFID card
     * This handles all the business logic for attendance marking
     */
    @Transactional
    public Map<String, Object> markAttendance(String rfidUid) {
        log.info("Attendance request received for RFID: {}", rfidUid);

        Map<String, Object> response = new HashMap<>();

        // Step 1: Check if student exists
        Student student = studentRepository.findByRfidUidAndIsActiveTrue(rfidUid)
                .orElse(null);

        if (student == null) {
            log.warn("Student not found for RFID: {}", rfidUid);
            response.put("status", "error");
            response.put("message", "Student not registered");
            return response;
        }

        log.info("Student found: {} (ID: {})", student.getStudentName(), student.getId());

        // Step 2: Check fee status
        if (student.getFeePaid() == Student.FeeStatus.NO) {
            log.warn("Fee not paid for student: {}", student.getStudentName());
            response.put("status", "denied");
            response.put("message", "Fee payment required. Please contact office.");
            response.put("studentName", student.getStudentName());
            response.put("studentId", student.getId());
            return response;
        }

        // Step 3: Check if already marked today
        LocalDate today = LocalDate.now();
        boolean alreadyMarked = attendanceRepository.existsByStudentAndAttendanceDate(student, today);

        if (alreadyMarked) {
            log.info("Attendance already marked today for: {}", student.getStudentName());
            response.put("status", "already_marked");
            response.put("message", "Attendance already marked today");
            response.put("studentName", student.getStudentName());
            response.put("studentId", student.getId());
            return response;
        }

        // Step 4: Mark attendance
        AttendanceRecord attendance = new AttendanceRecord();
        attendance.setStudent(student);
        attendance.setRfidUid(rfidUid);
        attendance.setAttendanceDate(today);
        attendance.setCheckInTime(LocalTime.now());

        // Determine status based on time (you can customize this)
        LocalTime currentTime = LocalTime.now();
        LocalTime lateThreshold = LocalTime.of(9, 0); // 9:00 AM

        if (currentTime.isAfter(lateThreshold)) {
            attendance.setStatus(AttendanceRecord.AttendanceStatus.LATE);
        } else {
            attendance.setStatus(AttendanceRecord.AttendanceStatus.PRESENT);
        }

        attendance.setFeeStatusAtScan(AttendanceRecord.FeeStatusAtScan.PAID);
        attendance.setAccessGranted(true);

        attendanceRepository.save(attendance);

        log.info("Attendance marked successfully for: {} at {}",
                student.getStudentName(), attendance.getCheckInTime());

        // Step 5: Return success response
        response.put("status", "granted");
        response.put("message", "Access granted. Attendance marked successfully.");
        response.put("studentName", student.getStudentName());
        response.put("studentId", student.getId());
        response.put("checkInTime", attendance.getCheckInTime().toString());
        response.put("attendanceStatus", attendance.getStatus().toString());

        return response;
    }

    /**
     * Get today's attendance records
     */
    public List<AttendanceRecord> getTodaysAttendance() {
        return attendanceRepository.findByAttendanceDate(LocalDate.now());
    }

    /**
     * Get attendance by date
     */
    public List<AttendanceRecord> getAttendanceByDate(LocalDate date) {
        return attendanceRepository.findByAttendanceDate(date);
    }

    /**
     * Get student's attendance history
     */
    public List<AttendanceRecord> getStudentAttendance(Long studentId) {
        return attendanceRepository.findByStudentIdOrderByAttendanceDateDesc(studentId);
    }

    /**
     * Get attendance count for today
     */
    public long getTodaysAttendanceCount() {
        return attendanceRepository.countByAttendanceDate(LocalDate.now());
    }

    /**
     * Get attendance for date range
     */
    public List<AttendanceRecord> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findByAttendanceDateBetween(startDate, endDate);
    }

    /**
     * Get attendance by school for today
     */
    public List<AttendanceRecord> getTodaysAttendanceBySchool(Long schoolId) {
        return attendanceRepository.findTodaysAttendanceBySchool(schoolId, LocalDate.now());
    }
}