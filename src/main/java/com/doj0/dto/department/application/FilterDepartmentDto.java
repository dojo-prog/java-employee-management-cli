package com.doj0.dto.department.application;

import com.doj0.domain.enums.sorting.DepartmentSortBy;
import com.doj0.domain.enums.sorting.SortOrder;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FilterDepartmentDto {

    private String search;
    private Boolean isActive;

    private DepartmentSortBy sortBy;
    private SortOrder sortOrder;
}
