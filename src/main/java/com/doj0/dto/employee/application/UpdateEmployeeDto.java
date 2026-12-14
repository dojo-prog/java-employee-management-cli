package com.doj0.dto.employee.application;


import java.time.LocalDate;

import com.doj0.domain.enums.EmploymentStatus;
import com.doj0.domain.enums.EmploymentType;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpdateEmployeeDto {

    private String firstName; 
    private String lastName;
    private String email;
    private String phoneNumber;

    private EmploymentType employmentType;
    private EmploymentStatus employmentStatus;   

    private LocalDate dateHired;
}
