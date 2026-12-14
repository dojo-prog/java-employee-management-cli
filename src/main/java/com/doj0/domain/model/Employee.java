package com.doj0.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.doj0.domain.enums.EmploymentStatus;
import com.doj0.domain.enums.EmploymentType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Employee {

    private UUID id; 
    private String employeeNumber; 

    private String firstName; 
    private String lastName;
    private String email;
    private String phoneNumber;

    private EmploymentType employmentType;
    private EmploymentStatus employmentStatus;
    
    private UUID departmentId;
    
    private LocalDate dateHired;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt; 
}
