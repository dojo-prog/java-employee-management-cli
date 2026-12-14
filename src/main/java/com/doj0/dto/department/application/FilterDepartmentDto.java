package com.doj0.dto.department.application;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FilterDepartmentDto {

    private String search;
    private Boolean isActive;
}
