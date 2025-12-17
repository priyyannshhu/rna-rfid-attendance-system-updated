package com.attendance.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "attendance_records",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"student_id", "attendance_date"})
        },
        indexes = {
                @Index(name = "idx_student", columnList = "student_id"),
                @Index(name = "idx_date", columnList = "attendance_date"),
                @Index(name = "idx_rfid", columnList = "rfid_uid"),
                @Index(name = "idx_status", columnList = "status")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Student & RFID Information
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @JsonIgnore
    private Student student;

    @Column(name = "rfid_uid", nullable = false, length = 50)
    private String rfidUid;

    // Attendance Information
    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "check_in_time", nullable = false)
    private LocalTime checkInTime;

    // ⭐ UPDATED: Added PRESENT_UNPAID status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttendanceStatus status = AttendanceStatus.PRESENT;

    // Fee Validation
    @Enumerated(EnumType.STRING)
    @Column(name = "fee_status_at_scan", nullable = false)
    private FeeStatusAtScan feeStatusAtScan;

    @Column(name = "access_granted")
    private Boolean accessGranted = true;

    // Additional Info
    @Column(name = "device_id", length = 50)
    private String deviceId;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ============================================
    // Enums
    // ============================================

    public enum AttendanceStatus {
        PRESENT,         // On time + fee paid
        LATE,           // Late + fee paid
        PRESENT_UNPAID  // ⭐ NEW: Present but fee not paid (Yellow status)
    }

    public enum FeeStatusAtScan {
        PAID, 
        UNPAID
    }

    // ============================================
    // Helper Methods
    // ============================================

    /**
     * Get color code for UI display
     */
    public String getStatusColor() {
        return switch (status) {
            case PRESENT -> "green";
            case LATE -> "orange";
            case PRESENT_UNPAID -> "yellow";
        };
    }

    /**
     * Get status display text
     */
    public String getStatusText() {
        return switch (status) {
            case PRESENT -> "Present";
            case LATE -> "Late";
            case PRESENT_UNPAID -> "Present (Fees Pending)";
        };
    }
}