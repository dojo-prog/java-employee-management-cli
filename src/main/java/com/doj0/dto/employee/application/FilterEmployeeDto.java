package com.doj0.dto.employee.application;

import java.time.LocalDate;
import java.util.UUID;

import com.doj0.domain.enums.EmploymentStatus;
import com.doj0.domain.enums.EmploymentType;
import com.doj0.domain.enums.sorting.EmployeeSortBy;
import com.doj0.domain.enums.sorting.SortOrder;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FilterEmployeeDto {

    private String search; 
    
    private EmploymentType employmentType;
    private EmploymentStatus employmentStatus;
    
    private UUID departmentId; 

    private LocalDate minHiredDate; 
    private LocalDate maxHiredDate;

    private EmployeeSortBy sortBy;
    private SortOrder sortOrder;
}
