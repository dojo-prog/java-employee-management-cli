package com.doj0.dto.department.application;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegisterDepartmentDto {

    private String departmentCode; 
    private String name; 
    private String description; 
    
    private Boolean active;
}
