package com.university.dto;

import com.university.entity.User;
import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String email;
    private String firstName;
    private String lastName;
    private User.UserRole role;
    private String studentNumber; // For students
    private String employeeNumber; // For instructors
    private String department;
}

