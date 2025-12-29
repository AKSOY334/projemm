package com.university.controller;

import com.university.dto.ApiResponse;
import com.university.dto.LoginRequest;
import com.university.dto.RegisterRequest;
import com.university.entity.Student;
import com.university.entity.Instructor;
import com.university.entity.User;
import com.university.dao.StudentRepository;
import com.university.dao.InstructorRepository;
import com.university.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private InstructorRepository instructorRepository;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@RequestBody RegisterRequest request) {
        try {
            User user = authService.registerUser(
                request.getUsername(),
                request.getPassword(),
                request.getEmail(),
                request.getFirstName(),
                request.getLastName(),
                request.getRole()
            );
            
            // Create student or instructor record
            if (request.getRole() == User.UserRole.STUDENT && request.getStudentNumber() != null) {
                Student student = new Student();
                student.setUser(user);
                student.setStudentNumber(request.getStudentNumber());
                student.setDepartment(request.getDepartment());
                studentRepository.save(student);
            } else if (request.getRole() == User.UserRole.INSTRUCTOR && request.getEmployeeNumber() != null) {
                Instructor instructor = new Instructor();
                instructor.setUser(user);
                instructor.setEmployeeNumber(request.getEmployeeNumber());
                instructor.setDepartment(request.getDepartment());
                instructorRepository.save(instructor);
            }
            
            return ResponseEntity.ok(ApiResponse.success("User registered successfully", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<User>> login(@RequestBody LoginRequest request) {
        try {
            User user = authService.authenticate(request.getUsername(), request.getPassword());
            return ResponseEntity.ok(ApiResponse.success("Login successful", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}

