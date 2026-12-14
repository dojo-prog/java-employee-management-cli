package com.doj0.mapper.input;

import com.doj0.domain.enums.sorting.DepartmentSortBy;
import com.doj0.domain.enums.sorting.SortOrder;
import com.doj0.dto.department.application.FilterDepartmentDto;
import com.doj0.dto.department.application.RegisterDepartmentDto;
import com.doj0.dto.department.application.UpdateDepartmentDto;
import com.doj0.dto.department.input.FilterDepartmentInputDto;
import com.doj0.dto.department.input.RegisterDepartmentInputDto;
import com.doj0.dto.department.input.UpdateDepartmentInputDto;

public class DepartmentInputMapper extends InputMapper {

    public RegisterDepartmentDto toRegisterDto(
        RegisterDepartmentInputDto input
    ) {

        return new RegisterDepartmentDto(
            input.getName(), 
            input.getDescription(), 
            input.getActive() 
        );
    }

    public UpdateDepartmentDto toUpdateDto(
        UpdateDepartmentInputDto input
    ) {
        
        return new UpdateDepartmentDto(
            input.getName(), 
            input.getDescription(), 
            input.getActive() 
        ); 
    }

    public FilterDepartmentDto toFilterDto(
        FilterDepartmentInputDto input
    ) {
        String search = null; 
        Boolean isActive = null; 
        DepartmentSortBy sortBy = null;
        SortOrder sortOrder = null;

        if (hasValue(input.getSearch())) {
            search = input.getSearch();
        }

        if (hasValue(input.getIsActive())) {
            isActive = input.getIsActive();
        }

        if (hasValue(input.getSortBy())) {
            sortBy = toSortBy(input.getSortBy());
        }

        if (hasValue(input.getSortOrder())) {
            sortOrder = toSortOrder(input.getSortOrder());
        }

        return new FilterDepartmentDto(
            search, 
            isActive, 
            sortBy, 
            sortOrder
        );
    }

    // Helpers

    private  DepartmentSortBy toSortBy(String value) {
        try {
            
            return DepartmentSortBy.valueOf(value);

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid department sorter",
                e
            );
        }
    }
}
