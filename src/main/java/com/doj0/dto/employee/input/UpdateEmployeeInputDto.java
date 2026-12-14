package com.doj0.dto.employee.input;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateEmployeeInputDto {

    private String firstName; 
    private String lastName;
    private String email;
    private String phoneNumber;

    private String employmentType;
    private String employmentStatus;

    private String dateHired;
}
