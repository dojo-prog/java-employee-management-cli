package com.doj0.mapper.file;

import com.doj0.domain.model.Employee;

public class EmployeeFileMapper 
    extends FileMapper {

    public Employee toEmployee(
        String csvRow
    ) {
        try {
            String[] cols = returnColumns(csvRow, 12);

            return new Employee(
                toUuid(
                    resolveBlank(cols[0])
                ),
                resolveBlank(cols[1]),
                resolveBlank(cols[2]),   
                resolveBlank(cols[3]),   
                resolveBlank(cols[4]),   
                resolveBlank(cols[5]),
                toEmploymentType(
                    resolveBlank(cols[6])
                ),
                toEmploymentStatus(
                    resolveBlank(cols[7])
                ),
                toUuid(
                    resolveBlank(cols[8])
                ),
                toLocalDate(
                    resolveBlank(cols[9])
                ),
                toLocalDateTime(
                    resolveBlank(cols[10])
                ),
                toLocalDateTime(
                    resolveBlank(cols[11])
                )
            );


        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid employee csv row",
                e
            );
        }
    }

    public String toCsvRow(
        Employee employee
    ) {
        return String.join(",", 
            resolveNull(employee.getId()),
            resolveNull(employee.getEmployeeNumber()),
            resolveNull(employee.getFirstName()),
            resolveNull(employee.getLastName()),
            resolveNull(employee.getEmail()),
            resolveNull(employee.getPhoneNumber()),
            resolveNull(employee.getEmploymentType()),
            resolveNull(employee.getEmploymentStatus()),
            resolveNull(employee.getDepartmentId()),
            resolveNull(employee.getDateHired()),
            resolveNull(employee.getCreatedAt()),
            resolveNull(employee.getUpdatedAt())
        );
    }
}
