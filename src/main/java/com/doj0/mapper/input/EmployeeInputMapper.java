package com.doj0.mapper.input;

import java.time.LocalDate;
import java.util.UUID;

import com.doj0.domain.enums.EmploymentStatus;
import com.doj0.domain.enums.EmploymentType;
import com.doj0.domain.enums.sorting.EmployeeSortBy;
import com.doj0.domain.enums.sorting.SortOrder;
import com.doj0.dto.employee.application.FilterEmployeeDto;
import com.doj0.dto.employee.application.RegisterEmployeeDto;
import com.doj0.dto.employee.application.UpdateEmployeeDto;
import com.doj0.dto.employee.input.FilterEmployeeInputDto;
import com.doj0.dto.employee.input.RegisterEmployeeInputDto;
import com.doj0.dto.employee.input.UpdateEmployeeInputDto;

public class EmployeeInputMapper extends InputMapper {

    public RegisterEmployeeDto toRegisterDto(
        RegisterEmployeeInputDto input
    ) {

        return new RegisterEmployeeDto(
            input.getFirstName(), 
            input.getLastName(), 
            input.getEmail(), 
            input.getPhoneNumber(), 
            toEmploymentType(input.getEmploymentType()), 
            toEmploymentStatus(input.getEmploymentStatus()), 
            toUuid(input.getDepartmentId()),
            toLocalDate(input.getDateHired())
        );
            
    }

    public UpdateEmployeeDto toUpdateDto(
        UpdateEmployeeInputDto input
    ) {
        String fname = null;
        String lname = null;
        String email = null;
        String phoneNumber = null;
        EmploymentType employmentType = null;
        EmploymentStatus employmentStatus = null;
        LocalDate dateHired = null;

        if (input.getFirstName() != null) {
            fname = input.getFirstName().trim();
        }

        if (input.getLastName() != null) {
            lname = input.getLastName().trim();
        }

        if (input.getEmail() != null) {
            email = input.getEmail()
                .trim()
                .toLowerCase();
        }

        if (input.getPhoneNumber() != null) {
            phoneNumber = input.getPhoneNumber()
                .trim();
        }

        if (input.getEmploymentType() != null) {
            employmentType = toEmploymentType(
                input.getEmploymentType()
            );
        }

        if (input.getEmploymentStatus() != null) {
            employmentStatus = toEmploymentStatus(
                input.getEmploymentStatus()
            );
        }

        if (input.getDateHired() != null) {
            dateHired = toLocalDate(
                input.getDateHired()
            );
        }

        return new UpdateEmployeeDto(
            fname, 
            lname, 
            email, 
            phoneNumber, 
            employmentType, 
            employmentStatus,
            dateHired
        );
    }

    public FilterEmployeeDto toFilterDto(
        FilterEmployeeInputDto input
    ) {
        String search = null;
        EmploymentType employmentType = null;
        EmploymentStatus employmentStatus = null; 
        UUID departmentId = null; 
        LocalDate minHiredDate = null;
        LocalDate maxHiredDate = null;
        EmployeeSortBy sortBy = null;
        SortOrder sortOrder = null; 

        if (hasValue(input.getSearch())) {
            search = input.getSearch();
        }

        if (hasValue(input.getEmploymentType())) {
            employmentType = toEmploymentType(
                input.getEmploymentType()
            );
        }

        if (hasValue(input.getEmploymentStatus())) {
            employmentStatus = toEmploymentStatus(
                input.getEmploymentStatus()
            );
        }

        if (hasValue(input.getDepartmentId())) {
            departmentId = toUuid(input.getDepartmentId());
        }

        if (hasValue(input.getMinHiredDate())) {
            minHiredDate = toLocalDate(input.getMinHiredDate());
        }

        if (hasValue(input.getSearch())) {
            maxHiredDate = toLocalDate(input.getMaxHiredDate());

        }

        if (hasValue(input.getSortBy())) {
            sortBy = toSortBy(input.getSortBy());
        }

        if (hasValue(input.getSortOrder())) {
            sortOrder = toSortOrder(input.getSortOrder());
        }

        return new FilterEmployeeDto(
            search, 
            employmentType, 
            employmentStatus, 
            departmentId, 
            minHiredDate, 
            maxHiredDate, 
            sortBy, 
            sortOrder
        );
    }

    // Helpers

    private EmployeeSortBy toSortBy(String value) {
        try {
            if (value == null) return null;
            return EmployeeSortBy.valueOf(value);

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid employee sorter",
                e
            );
        }
    }
}
