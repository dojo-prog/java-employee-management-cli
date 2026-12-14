package com.doj0.repository.employee;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.doj0.domain.model.Employee;
import com.doj0.dto.employee.application.FilterEmployeeDto;

public interface EmployeeRepository {

    Employee save(Employee employee);

    List<Employee> findAll();

    List<Employee> findByDepartmentId(UUID departmentId);

    List<Employee> find(FilterEmployeeDto filters);

    Optional<Employee> findById(UUID id);
    
    boolean deleteById(UUID id);
    
    boolean existsById(UUID id);
    
    boolean existsByEmployeeNumber(String employeeNumber);

    boolean existsByName(String firstName, String lastName);

    boolean existsByEmail(String email);

}
