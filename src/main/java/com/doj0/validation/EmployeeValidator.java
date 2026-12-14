package com.doj0.validation;

import com.doj0.dto.employee.input.RegisterEmployeeInputDto;
import com.doj0.dto.employee.input.UpdateEmployeeInputDto;

public class EmployeeValidator 
    extends Validator {

    public void validateRegisterInput(
        RegisterEmployeeInputDto dto
    ) {
        
        validateReqField(dto.getFirstName(), "First name");
        validateReqField(dto.getLastName(), "Last name");
        validateReqField(dto.getEmail(), "Email");
        validateReqField(dto.getEmploymentType(), "Employment type");
        validateReqField(dto.getEmploymentStatus(), "Employment status");
        validateReqField(dto.getDepartmentId(), "Department ID");
        validateReqField(dto.getDateHired(), "Date hired");

        validateEmail(dto.getEmail());
        validatePhoneNumber(dto.getPhoneNumber());

        validateSize(dto.getFirstName(), "First name", 2, 150);
        validateSize(dto.getLastName(), "Last name", 2, 150);
        validateSize(dto.getEmail(), "Email", 2, 255);

        if (dto.getPhoneNumber() != null) {
            validateSize(dto.getPhoneNumber(), "Phone number", 11, 11);
        }
    }

    public void validateUpdateInput(
        UpdateEmployeeInputDto dto
    ) {
        if (dto.getFirstName() == null &&
            dto.getLastName() == null &&
            dto.getEmail() == null &&
            dto.getPhoneNumber() == null &&
            dto.getEmploymentType() == null &&
            dto.getEmploymentStatus() == null &&
            dto.getDateHired() == null
        ) {
            throw new IllegalArgumentException(
                "At least one field must be provided"
            );
        }
    }
}
