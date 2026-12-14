package com.doj0.mapper.file;

import com.doj0.domain.model.Department;

public class DepartmentFileMapper extends FileMapper {

    public Department toDepartment(
        String csvRow
    ) {
        try {
            String[] cols = returnColumns(csvRow, 7);

            return new Department(
                toUuid(resolveBlank(cols[0])),
                resolveBlank(cols[1]),
                resolveBlank(cols[2]),
                resolveBlank(cols[3]),
                toBoolean(
                    resolveBlank(cols[4])
                ),
                toLocalDateTime(
                    resolveBlank(cols[5])
                ),
                toLocalDateTime(
                    resolveBlank(cols[6])
                )
            );
        
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid department csv row",
                e
            );
        }
    }

    public String toCsvRow(
        Department department
    ) {
        return String.join(",", 
            resolveNull(department.getId()),
            resolveNull(department.getDepartmentCode()),
            resolveNull(department.getName()),
            resolveNull(department.getDescription()),
            resolveNull(department.isActive()),
            resolveNull(department.getCreatedAt()),
            resolveNull(department.getUpdatedAt())
        );
    }
}
