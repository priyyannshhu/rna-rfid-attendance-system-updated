// ============================================
// Fixed Student.java
// ============================================
package com.attendance.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "students", indexes = {
        @Index(name = "idx_rfid", columnList = "rfid_uid"),
        @Index(name = "idx_school", columnList = "school_id"),
        @Index(name = "idx_class", columnList = "class_id"),
        @Index(name = "idx_section", columnList = "section_id"),
        @Index(name = "idx_fee_status", columnList = "fee_paid")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // RFID Information
    @Column(name = "rfid_uid", nullable = false, unique = true, length = 50)
    private String rfidUid;

    // Personal Information
    @Column(name = "student_name", nullable = false, length = 200)
    private String studentName;

    @Column(name = "roll_number", length = 50)
    private String rollNumber;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Gender gender;

    @Column(length = 20)
    private String phone;

    @Column(name = "parent_phone", length = 20)
    private String parentPhone;

    @Column(length = 100)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String address;

    // Academic Information - Keep these for serialization
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "class_id", nullable = false)
    private Class classEntity;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @Column(name = "admission_date")
    private LocalDate admissionDate;

    // Fee Information
    @Enumerated(EnumType.STRING)
    @Column(name = "fee_paid", nullable = false)
    private FeeStatus feePaid = FeeStatus.NO;

    @Column(name = "fee_amount", precision = 10, scale = 2)
    private BigDecimal feeAmount = BigDecimal.ZERO;

    @Column(name = "fee_paid_date")
    private LocalDate feePaidDate;

    @Column(name = "fee_due_date")
    private LocalDate feeDueDate;

    // Status
    @Column(name = "is_active")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    @JsonIgnore  // ← CRITICAL: Prevents infinite loop
    private List<AttendanceRecord> attendanceRecords;

    // Enums
    public enum Gender {
        Male, Female, Other
    }

    public enum FeeStatus {
        YES, NO
    }
}