package com.doj0.dto.department.input;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegisterDepartmentInputDto {

    private String name; 
    private String description; 
    
    private Boolean active; 
}
