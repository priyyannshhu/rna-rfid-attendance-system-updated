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
     * ⭐ MODIFIED: Mark attendance with support for unpaid students
     * NOW: Unpaid students can scan and get PRESENT_UNPAID status (Yellow)
     */
    @Transactional
    public Map<String, Object> markAttendance(String rfidUid) {
        log.info("📱 Attendance request received for RFID: {}", rfidUid);

        Map<String, Object> response = new HashMap<>();

        // Step 1: Check if student exists
        Student student = studentRepository.findByRfidUidAndIsActiveTrue(rfidUid)
                .orElse(null);

        if (student == null) {
            log.warn("❌ Student not found for RFID: {}", rfidUid);
            response.put("status", "error");
            response.put("message", "Student not registered");
            return response;
        }

        log.info("✅ Student found: {} (ID: {}, Fee: {})", 
                student.getStudentName(), student.getId(), student.getFeePaid());

        // Step 2: Check if already marked today
        LocalDate today = LocalDate.now();
        boolean alreadyMarked = attendanceRepository.existsByStudentAndAttendanceDate(student, today);

        if (alreadyMarked) {
            log.info("⚠️ Attendance already marked today for: {}", student.getStudentName());
            response.put("status", "already_marked");
            response.put("message", "Attendance already marked today");
            response.put("studentName", student.getStudentName());
            response.put("studentId", student.getId());
            return response;
        }

        // ⭐ MODIFIED LOGIC: Allow unpaid students to mark attendance
        // Determine status based on fee status AND time
        LocalTime currentTime = LocalTime.now();
        LocalTime lateThreshold = LocalTime.of(9, 0); // 9:00 AM

        AttendanceRecord attendance = new AttendanceRecord();
        attendance.setStudent(student);
        attendance.setRfidUid(rfidUid);
        attendance.setAttendanceDate(today);
        attendance.setCheckInTime(currentTime);
        attendance.setAccessGranted(true); // Always grant access now

        // Determine status
        if (student.getFeePaid() == Student.FeeStatus.NO) {
            // ⭐ UNPAID: Mark as PRESENT_UNPAID (Yellow status)
            attendance.setStatus(AttendanceRecord.AttendanceStatus.PRESENT_UNPAID);
            attendance.setFeeStatusAtScan(AttendanceRecord.FeeStatusAtScan.UNPAID);
            
            log.info("🟡 Marking as PRESENT_UNPAID for: {}", student.getStudentName());
            
            response.put("status", "granted_unpaid");
            response.put("message", "Attendance marked. Please pay fees soon.");
            response.put("feeWarning", "Fee payment pending");
            
        } else {
            // PAID: Normal flow - check if late
            if (currentTime.isAfter(lateThreshold)) {
                attendance.setStatus(AttendanceRecord.AttendanceStatus.LATE);
            } else {
                attendance.setStatus(AttendanceRecord.AttendanceStatus.PRESENT);
            }
            attendance.setFeeStatusAtScan(AttendanceRecord.FeeStatusAtScan.PAID);
            
            log.info("✅ Marking as {} for: {}", 
                    attendance.getStatus(), student.getStudentName());
            
            response.put("status", "granted");
            response.put("message", "Access granted. Attendance marked successfully.");
        }

        // Save attendance record
        attendanceRepository.save(attendance);

        // Common response fields
        response.put("studentName", student.getStudentName());
        response.put("studentId", student.getId());
        response.put("checkInTime", attendance.getCheckInTime().toString());
        response.put("attendanceStatus", attendance.getStatus().toString());
        response.put("feeStatus", student.getFeePaid().toString());

        log.info("✅ Attendance marked successfully for: {} at {}", 
                student.getStudentName(), attendance.getCheckInTime());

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

    /**
     * ⭐ NEW: Get attendance by school, class, and date
     */
    public List<AttendanceRecord> getAttendanceBySchoolClassDate(
            Long schoolId, Long classId, LocalDate date) {
        if (classId != null) {
            return attendanceRepository.findAttendanceByClassAndDate(classId, date);
        }
        return attendanceRepository.findTodaysAttendanceBySchool(schoolId, date);
    }

    /**
     * ⭐ NEW: Get unpaid attendance count for today
     */
    public long getTodaysUnpaidAttendanceCount() {
        return attendanceRepository.countUnpaidAttendanceByDate(LocalDate.now());
    }

    /**
     * ⭐ NEW: Get unpaid attendance records for today
     */
    public List<AttendanceRecord> getTodaysUnpaidAttendance() {
        return attendanceRepository.findUnpaidAttendanceByDate(LocalDate.now());
    }

    /**
     * ⭐ NEW: Get attendance by school and date range
     */
    public List<AttendanceRecord> getAttendanceBySchoolAndDateRange(
            Long schoolId, LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findAttendanceBySchoolAndDateRange(schoolId, startDate, endDate);
    }

    /**
     * ⭐ NEW: Get attendance statistics for today
     */
    public Map<String, Long> getTodaysAttendanceStats() {
        List<Object[]> stats = attendanceRepository.getAttendanceStatsByDate(LocalDate.now());
        Map<String, Long> statsMap = new HashMap<>();
        
        for (Object[] stat : stats) {
            AttendanceRecord.AttendanceStatus status = (AttendanceRecord.AttendanceStatus) stat[0];
            Long count = (Long) stat[1];
            statsMap.put(status.toString(), count);
        }
        
        return statsMap;
    }
}