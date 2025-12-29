package com.university.controller;

import com.university.dto.ApiResponse;
import com.university.entity.Enrollment;
import com.university.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enrollments")
@CrossOrigin(origins = "*")
public class EnrollmentController {
    
    @Autowired
    private EnrollmentService enrollmentService;
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<Enrollment>>> getStudentEnrollments(@PathVariable Long studentId) {
        List<Enrollment> enrollments = enrollmentService.getStudentEnrollments(studentId);
        return ResponseEntity.ok(ApiResponse.success(enrollments));
    }
    
    @GetMapping("/section/{sectionId}")
    public ResponseEntity<ApiResponse<List<Enrollment>>> getSectionEnrollments(@PathVariable Long sectionId) {
        List<Enrollment> enrollments = enrollmentService.getSectionEnrollments(sectionId);
        return ResponseEntity.ok(ApiResponse.success(enrollments));
    }
    
    @PostMapping("/enroll")
    public ResponseEntity<ApiResponse<Enrollment>> enrollStudent(@RequestBody Map<String, Long> request) {
        try {
            Long studentId = request.get("studentId");
            Long sectionId = request.get("sectionId");
            
            Enrollment enrollment = enrollmentService.enrollStudent(studentId, sectionId);
            return ResponseEntity.ok(ApiResponse.success("Enrollment successful", enrollment));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @DeleteMapping("/{enrollmentId}")
    public ResponseEntity<ApiResponse<Void>> dropEnrollment(@PathVariable Long enrollmentId) {
        try {
            enrollmentService.dropEnrollment(enrollmentId);
            return ResponseEntity.ok(ApiResponse.success("Enrollment dropped successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}

