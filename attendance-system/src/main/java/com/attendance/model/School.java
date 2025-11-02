
// ============================================
// Fixed School.java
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
@Table(name = "schools")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_name", nullable = false, unique = true, length = 200)
    private String schoolName;

    @Column(name = "school_code", nullable = false, unique = true, length = 50)
    private String schoolCode;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(length = 20)
    private String phone;

    @Column(length = 100)
    private String email;

    @Column(name = "principal_name", length = 100)
    private String principalName;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships - IGNORE these in JSON to prevent circular reference
    @OneToMany(mappedBy = "school", cascade = CascadeType.ALL)
    @JsonIgnore  // ← CRITICAL: Prevents infinite loop
    private List<Class> classes;

    @OneToMany(mappedBy = "school", cascade = CascadeType.ALL)
    @JsonIgnore  // ← CRITICAL: Prevents infinite loop
    private List<Student> students;
}
