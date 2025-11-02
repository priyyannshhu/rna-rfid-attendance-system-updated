package com.attendance.controller;

import com.attendance.model.AttendanceRecord;
import com.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*") // Allow ESP32 to access
public class AttendanceController {

    private final AttendanceService attendanceService;

    /**
     * MAIN ENDPOINT - ESP32 calls this when card is scanned
     * POST /api/attendance/{rfidUid}
     *
     * Example: POST http://192.168.1.100:8080/api/attendance/A1B2C3D4
     */
    @PostMapping("/{rfidUid}")
    public ResponseEntity<Map<String, Object>> markAttendance(@PathVariable String rfidUid) {
        log.info("=== Attendance Request Received ===");
        log.info("RFID UID: {}", rfidUid);
        log.info("Timestamp: {}", LocalDateTime.now());

        try {
            Map<String, Object> response = attendanceService.markAttendance(rfidUid);

            // Add timestamp to response
            response.put("timestamp", LocalDateTime.now().toString());

            String status = (String) response.get("status");

            log.info("Response Status: {}", status);
            log.info("=== Request Completed ===\n");

            // Return appropriate HTTP status
            if ("granted".equals(status)) {
                return ResponseEntity.ok(response);
            } else if ("denied".equals(status)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            } else if ("already_marked".equals(status)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

        } catch (Exception e) {
            log.error("Error processing attendance: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "status", "error",
                            "message", "Internal server error: " + e.getMessage(),
                            "timestamp", LocalDateTime.now().toString()
                    ));
        }
    }

    /**
     * Get today's attendance
     * GET /api/attendance/today
     */
    @GetMapping("/today")
    public ResponseEntity<List<AttendanceRecord>> getTodaysAttendance() {
        log.info("Fetching today's attendance");
        List<AttendanceRecord> records = attendanceService.getTodaysAttendance();
        return ResponseEntity.ok(records);
    }

    /**
     * Get attendance by date
     * GET /api/attendance/date/{date}
     * Example: GET /api/attendance/date/2024-11-01
     */
    @GetMapping("/date/{date}")
    public ResponseEntity<List<AttendanceRecord>> getAttendanceByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("Fetching attendance for date: {}", date);
        List<AttendanceRecord> records = attendanceService.getAttendanceByDate(date);
        return ResponseEntity.ok(records);
    }

    /**
     * Get student's attendance history
     * GET /api/attendance/student/{studentId}
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AttendanceRecord>> getStudentAttendance(@PathVariable Long studentId) {
        log.info("Fetching attendance for student ID: {}", studentId);
        List<AttendanceRecord> records = attendanceService.getStudentAttendance(studentId);
        return ResponseEntity.ok(records);
    }

    /**
     * Get attendance count for today
     * GET /api/attendance/count/today
     */
    @GetMapping("/count/today")
    public ResponseEntity<Map<String, Object>> getTodaysAttendanceCount() {
        long count = attendanceService.getTodaysAttendanceCount();
        return ResponseEntity.ok(Map.of(
                "date", LocalDate.now().toString(),
                "count", count
        ));
    }

    /**
     * Get attendance by date range
     * GET /api/attendance/range?startDate=2024-11-01&endDate=2024-11-30
     */
    @GetMapping("/range")
    public ResponseEntity<List<AttendanceRecord>> getAttendanceByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Fetching attendance from {} to {}", startDate, endDate);
        List<AttendanceRecord> records = attendanceService.getAttendanceByDateRange(startDate, endDate);
        return ResponseEntity.ok(records);
    }

    /**
     * Get today's attendance by school
     * GET /api/attendance/school/{schoolId}/today
     */
    @GetMapping("/school/{schoolId}/today")
    public ResponseEntity<List<AttendanceRecord>> getTodaysAttendanceBySchool(@PathVariable Long schoolId) {
        log.info("Fetching today's attendance for school ID: {}", schoolId);
        List<AttendanceRecord> records = attendanceService.getTodaysAttendanceBySchool(schoolId);
        return ResponseEntity.ok(records);
    }

    /**
     * Health check endpoint
     * GET /api/attendance/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Attendance API",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}