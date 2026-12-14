package com.doj0.repository.department;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.doj0.domain.model.Department;
import com.doj0.dto.department.application.FilterDepartmentDto;
import com.doj0.repository.FileRepository;

public class FileDepartmentRepository
    implements DepartmentRepository, FileRepository<UUID, Department> {

    @Override
    public Map<UUID, Department> loadInstances() {
        return null;
    }

    @Override
    public void saveInstances(Map<UUID, Department> instances) {
    }

    @Override
    public Department save(Department department) {
        return null;
    }

    @Override
    public List<Department> findAll() {
        return null;
    }

    @Override
    public List<Department> find(FilterDepartmentDto filters) {
        return null;
    }

    @Override
    public Optional<Department> findById(UUID id) {
        return null;
    }

    @Override
    public boolean deleteById(UUID id) {
        return false;
    }

    @Override
    public boolean existsByName(String name) {
        return false;
    }

    @Override
    public boolean existsByDepartmentCode(String departmentCode) {
        return false;
    }

        
}
