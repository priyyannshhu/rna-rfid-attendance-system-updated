// ============================================
// Fixed Class.java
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

import java.time.LocalDateTime;
import java.util.List;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "classes", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"school_id", "class_number", "academic_year"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Class {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    @JsonIgnore  // ← CRITICAL: Prevents school from being serialized
    private School school;

    @Column(name = "class_name", nullable = false, length = 50)
    private String className;

    @Column(name = "class_number", nullable = false)
    private Integer classNumber;

    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "classEntity", cascade = CascadeType.ALL)
    @JsonIgnore  // ← CRITICAL: Prevents infinite loop
    private List<Section> sections;

    @OneToMany(mappedBy = "classEntity", cascade = CascadeType.ALL)
    @JsonIgnore  // ← CRITICAL: Prevents infinite loop
    private List<Student> students;
}
