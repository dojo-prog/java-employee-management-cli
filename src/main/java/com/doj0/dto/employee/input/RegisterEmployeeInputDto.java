package com.doj0.dto.employee.input;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegisterEmployeeInputDto {

    private String firstName; 
    private String lastName;
    private String email;
    private String phoneNumber;

    private String employmentType;
    private String employmentStatus;
    
    private String departmentId;
    private String dateHired;
}
