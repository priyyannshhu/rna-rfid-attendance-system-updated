package com.attendance.controller;

import com.attendance.model.Student;
import com.attendance.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class StudentController {

    private final StudentService studentService;

    /**
     * Create new student
     * POST /api/students
     */
    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        log.info("Creating new student: {}", student.getStudentName());
        try {
            Student created = studentService.createStudent(student);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            log.error("Error creating student: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    /**
     * Get all students
     * GET /api/students
     */
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        log.info("Fetching all students");
        List<Student> students = studentService.getAllActiveStudents();
        return ResponseEntity.ok(students);
    }

    /**
     * Get student by ID
     * GET /api/students/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        log.info("Fetching student with ID: {}", id);
        return studentService.getStudentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get student by RFID UID
     * GET /api/students/rfid/{uid}
     */
    @GetMapping("/rfid/{uid}")
    public ResponseEntity<Student> getStudentByRfidUid(@PathVariable String uid) {
        log.info("Fetching student with RFID: {}", uid);
        return studentService.getStudentByRfidUid(uid)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update student
     * PUT /api/students/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @RequestBody Student student) {
        log.info("Updating student with ID: {}", id);
        try {
            Student updated = studentService.updateStudent(id, student);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("Error updating student: ", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Update fee status
     * PUT /api/students/{id}/fee
     */
    @PutMapping("/{id}/fee")
    public ResponseEntity<Student> updateFeeStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> feeData) {
        log.info("Updating fee status for student ID: {}", id);
        try {
            Student.FeeStatus feeStatus = Student.FeeStatus.valueOf(feeData.get("feePaid"));
            Student updated = studentService.updateFeeStatus(id, feeStatus);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            log.error("Error updating fee status: ", e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Delete student (soft delete)
     * DELETE /api/students/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        log.info("Deleting student with ID: {}", id);
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Error deleting student: ", e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get students by class and section
     * GET /api/students/class/{classId}/section/{sectionId}
     */
    @GetMapping("/class/{classId}/section/{sectionId}")
    public ResponseEntity<List<Student>> getStudentsByClassAndSection(
            @PathVariable Long classId,
            @PathVariable Long sectionId) {
        log.info("Fetching students for class {} section {}", classId, sectionId);
        List<Student> students = studentService.getStudentsByClassAndSection(classId, sectionId);
        return ResponseEntity.ok(students);
    }

    /**
     * Get students with unpaid fees
     * GET /api/students/unpaid-fees
     */
    @GetMapping("/unpaid-fees")
    public ResponseEntity<List<Student>> getStudentsWithUnpaidFees() {
        log.info("Fetching students with unpaid fees");
        List<Student> students = studentService.getStudentsWithUnpaidFees();
        return ResponseEntity.ok(students);
    }

    /**
     * Get students with overdue fees
     * GET /api/students/overdue-fees
     */
    @GetMapping("/overdue-fees")
    public ResponseEntity<List<Student>> getStudentsWithOverdueFees() {
        log.info("Fetching students with overdue fees");
        List<Student> students = studentService.getStudentsWithOverdueFees();
        return ResponseEntity.ok(students);
    }

    /**
     * Search students by name
     * GET /api/students/search?name=Rahul
     */
    @GetMapping("/search")
    public ResponseEntity<List<Student>> searchStudents(@RequestParam String name) {
        log.info("Searching students with name: {}", name);
        List<Student> students = studentService.searchStudentsByName(name);
        return ResponseEntity.ok(students);
    }

    /**
     * Get unpaid fees count
     * GET /api/students/unpaid-fees/count
     */
    @GetMapping("/unpaid-fees/count")
    public ResponseEntity<Map<String, Long>> getUnpaidFeesCount() {
        long count = studentService.getUnpaidFeesCount();
        return ResponseEntity.ok(Map.of("unpaidCount", count));
    }
}
