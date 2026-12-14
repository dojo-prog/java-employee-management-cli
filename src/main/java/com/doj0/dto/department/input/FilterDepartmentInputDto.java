package com.doj0.dto.department.input;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FilterDepartmentInputDto {

    private String search;
    private Boolean isActive; 
    
    private String sortBy; 
    private String sortOrder;
}
