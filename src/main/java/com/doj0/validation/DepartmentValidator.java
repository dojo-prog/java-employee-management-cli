package com.doj0.validation;

import com.doj0.dto.department.input.RegisterDepartmentInputDto;
import com.doj0.dto.department.input.UpdateDepartmentInputDto;

public class DepartmentValidator
    extends Validator {

    public void validateRegisterInput(
        RegisterDepartmentInputDto dto
    ) {

        validateReqField(dto.getName(), "Department name");

        validateSize(dto.getName(), "Department name", 2, 255);

        if (dto.getDescription() != null) {
            validateSize(dto.getDescription(), "Description", 10, 355);
        }
    }

    public void validateUpdateInput(
        UpdateDepartmentInputDto dto
    ) {
        if (dto.getName() == null &&
            dto.getDescription() == null &&
            dto.getActive() == null
        ) {
            throw new IllegalArgumentException(
                "At least one field must be provided"
            );
        }
    }

}
