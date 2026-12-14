package com.doj0.repository.department;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.doj0.domain.model.Department;
import com.doj0.dto.department.application.FilterDepartmentDto;

public interface DepartmentRepository {

    Department save(Department department);

    List<Department> findAll();

    List<Department> find(FilterDepartmentDto filters);

    Optional<Department> findById(UUID id);

    boolean deleteById(UUID id);

    boolean existsByName(String name);
    
    boolean existsByDepartmentCode(String departmentCode);
}
