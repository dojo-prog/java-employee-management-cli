package com.doj0.repository.employee;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.doj0.domain.model.Employee;
import com.doj0.dto.employee.application.FilterEmployeeDto;
import com.doj0.repository.FileRepository;

public class FileEmployeeRepository 
    implements EmployeeRepository, FileRepository<UUID, Employee> {

    @Override
    public Map<UUID, Employee> loadInstances() {
        return null;
    }

    @Override
    public void saveInstances(Map<UUID, Employee> instances) {
        
    }     

    @Override
    public Employee save(Employee employee) {
        return null;
    }

    @Override
    public List<Employee> findAll() {
        return null;
    }

    @Override
    public List<Employee> findByDepartmentId(UUID departmentId) {
        return null;
    }

    @Override
    public List<Employee> find(FilterEmployeeDto filters) {
        return null;
    }

    @Override
    public Optional<Employee> findById(UUID id) {
        return null;
    }

    @Override
    public boolean deleteById(UUID id) {
        return false;
    }

    @Override
    public boolean existsById(UUID id) {
        return false;
    }

    @Override
    public boolean existsByEmployeeNumber(String employeeNumber) {
        return false;
    }

    @Override
    public boolean existsByName(String firstName, String lastName) {
        return false;
    }

    @Override
    public boolean existsByEmail(String email) {
        return false;
    }

}
