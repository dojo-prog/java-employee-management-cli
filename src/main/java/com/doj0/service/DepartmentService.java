package com.doj0.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.UUID;

import com.doj0.domain.model.Department;
import com.doj0.dto.department.application.RegisterDepartmentDto;
import com.doj0.dto.department.application.UpdateDepartmentDto;
import com.doj0.dto.department.input.FilterDepartmentInputDto;
import com.doj0.dto.department.input.RegisterDepartmentInputDto;
import com.doj0.dto.department.input.UpdateDepartmentInputDto;
import com.doj0.exception.DepartmentNotFoundException;
import com.doj0.exception.DuplicateDepartmentException;
import com.doj0.mapper.input.DepartmentInputMapper;
import com.doj0.repository.department.DepartmentRepository;
import com.doj0.validation.DepartmentValidator;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository repository;
    private final DepartmentInputMapper inputMapper;
    private final DepartmentValidator validator;

    private final Clock clock;

    public List<Department> getAllDepartments() {
        return repository.findAll();
    }

    public List<Department> getDepartments(
        FilterDepartmentInputDto input
    ) {
        return repository.find(
            inputMapper.toFilterDto(input)
        );
    }

    public Department getDepartmentById(String id) {
        return repository.findById(
            inputMapper.toUuid(id)
        )
        .orElseThrow(() -> 
            new DepartmentNotFoundException()
        );
    }

    public Department registerDepartment(
        RegisterDepartmentInputDto input
    ) {
        validator.validateRegisterInput(input);

        RegisterDepartmentDto dto 
            = inputMapper.toRegisterDto(input);

        if (repository.existsByName(
            dto.getName()
        )) {
            throw new DuplicateDepartmentException(
                "A department with this name already exists"
            );
        }

        return repository.save(
            new Department(
                UUID.randomUUID(),
                generateCode(dto.getName()),
                dto.getName(),
                dto.getDescription(),
                dto.getActive(),
                LocalDateTime.now(clock),
                null        
            )
        );
    }

    public Department updateDepartment(
        String id,
        UpdateDepartmentInputDto input
    ) {
        Department d = repository.findById(
            inputMapper.toUuid(id)
        )
        .orElseThrow(() -> 
            new DepartmentNotFoundException()
        );

        validator.validateUpdateInput(input);

        UpdateDepartmentDto dto = inputMapper.toUpdateDto(input);

        if (dto.getName() != null) {
            if (repository.existsByName(
                dto.getName()
            )) {
                throw new DuplicateDepartmentException(
                    "A department with this name already exists"
                );
            }
            d.setName(dto.getName());
        }

        if (dto.getDescription() != null) {
            d.setDescription(dto.getDescription());
        }

        if (dto.getActive() != null) {
            d.setActive(dto.getActive());
        }

        return repository.save(d);

    }
    
    public void deleteDepartmentById(
        String id
    ) {
        if (!repository.deleteById(
            inputMapper.toUuid(id)
        )) {
            throw new DepartmentNotFoundException();
        }
    }
    
    // Helpers

    private String generateCode(String name) {
        String nameCode = name.substring(0, 3).toUpperCase();
        long nextCount = repository.findAll()
            .stream()
            .count() + 1;

        return String.format(
            "DEP-%s-%d-%04d", 
            nameCode, 
            Year.now().getValue(), 
            nextCount
        );
    }
}
