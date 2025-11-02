// ============================================
// Fixed Section.java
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
@Table(name = "sections", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"class_id", "section_name"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    @JsonIgnore  // ← CRITICAL: Prevents class from being serialized
    private Class classEntity;

    @Column(name = "section_name", nullable = false, length = 10)
    private String sectionName;

    @Column(name = "class_teacher", length = 100)
    private String classTeacher;

    @Column(name = "max_students")
    private Integer maxStudents = 40;

    @Column(name = "room_number", length = 20)
    private String roomNumber;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "section", cascade = CascadeType.ALL)
    @JsonIgnore  // ← CRITICAL: Prevents infinite loop
    private List<Student> students;
}
