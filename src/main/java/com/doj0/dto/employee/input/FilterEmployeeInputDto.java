package com.doj0.dto.employee.input;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FilterEmployeeInputDto {

    private String search; 
    
    private String employmentType;
    private String employmentStatus;
    
    private String departmentId; 

    private String minHiredDate; 
    private String mayHiredDate; 

    private String sortBy;
    private String sortOrder;
}
