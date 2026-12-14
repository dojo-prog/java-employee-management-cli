package com.doj0.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.UUID;

import com.doj0.domain.model.Department;
import com.doj0.domain.model.Employee;
import com.doj0.dto.employee.application.RegisterEmployeeDto;
import com.doj0.dto.employee.application.UpdateEmployeeDto;
import com.doj0.dto.employee.input.FilterEmployeeInputDto;
import com.doj0.dto.employee.input.RegisterEmployeeInputDto;
import com.doj0.dto.employee.input.UpdateEmployeeInputDto;
import com.doj0.exception.DepartmentNotFoundException;
import com.doj0.exception.DuplicateEmployeeException;
import com.doj0.exception.EmployeeNotFoundException;
import com.doj0.mapper.input.EmployeeInputMapper;
import com.doj0.repository.department.DepartmentRepository;
import com.doj0.repository.employee.EmployeeRepository;
import com.doj0.validation.EmployeeValidator;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository repository;
    private final DepartmentRepository departmentRepository;

    private final EmployeeInputMapper inputMapper;
    private final EmployeeValidator validator; 

    private final Clock clock;

    public List<Employee> getAllEmployees() {
        return repository.findAll();
    }

    public List<Employee> getEmployees(
        FilterEmployeeInputDto input
    ) {
        return repository.find(
            inputMapper.toFilterDto(input)
        );
    }

    public List<Employee> getEmployeesByDepartment(
        String departmentId
    ) {
        return repository.findByDepartmentId(
            inputMapper.toUuid(departmentId)
        );
    }

    public Employee getEmployeeById(String id) {
        return repository.findById(
            inputMapper.toUuid(id)
        )
        .orElseThrow(() -> 
            new EmployeeNotFoundException()
        );        
    }

    public Employee registerEmployee(
        RegisterEmployeeInputDto input
    ) {
        validator.validateRegisterInput(input);

        RegisterEmployeeDto dto 
            = inputMapper.toRegisterDto(input);

        if (repository.existsByName(
            dto.getFirstName(), 
            dto.getLastName()
        )) {
            throw new DuplicateEmployeeException(
                "An employee with this name already exits"
            );
        }

        if (repository.existsByEmail(
            dto.getEmail()
        )) {
            throw new DuplicateEmployeeException(
                "An employee with this email already exits"
            );
        }

        return repository.save(
            new Employee(
                UUID.randomUUID(),
                generateEmployeeNumber(),
                dto.getFirstName(),
                dto.getLastName(),
                dto.getEmail(),
                dto.getPhoneNumber(),
                dto.getEmploymentType(),
                dto.getEmploymentStatus(),
                dto.getDepartmentId(),
                dto.getDateHired(),
                LocalDateTime.now(clock),
                null
            )
        );
    }

    public Employee updateEmployee(
        String id,
        UpdateEmployeeInputDto input
    ) {
        Employee e = repository.findById(
            inputMapper.toUuid(id)
        )
        .orElseThrow(() -> 
            new EmployeeNotFoundException()
        );

        validator.validateUpdateInput(input);

        UpdateEmployeeDto dto = inputMapper.toUpdateDto(input);

        String fname = dto.getFirstName() == null 
            ? e.getFirstName()
            : dto.getFirstName();

        String lname = dto.getLastName() == null 
            ? e.getLastName()
            : dto.getLastName();

        if (dto.getFirstName() != null ||
            dto.getLastName() != null
        ) {
            if (repository.existsByName(
                fname, 
                lname
            )) {
                throw new DuplicateEmployeeException(
                    "An employee with this name already exits"
                );
            }
            e.setFirstName(fname);
            e.setLastName(lname);
        }

        if (dto.getEmail() != null) {
            if (repository.existsByEmail(
                dto.getEmail()
            )) {
                throw new DuplicateEmployeeException(
                    "An employee with this email already exits"
                );
            }
            e.setEmail(dto.getEmail());
        }

        if (dto.getPhoneNumber() != null) {
            e.setPhoneNumber(dto.getPhoneNumber());
        }

        if (dto.getEmploymentType() != null) {
            e.setEmploymentType(dto.getEmploymentType());
        }

        if (dto.getEmploymentStatus() != null) {
            e.setEmploymentStatus(dto.getEmploymentStatus());
        }

        if (dto.getDateHired() != null) {
            e.setDateHired(dto.getDateHired());
        }

        return repository.save(e);
    }

    public Employee transferDepartment(
        String employeeId,
        String departmentId
    ) {
        Employee e = getEmployeeById(employeeId);
        Department d = departmentRepository.findById(
            inputMapper.toUuid(departmentId)
        )
        .orElseThrow(() -> 
            new DepartmentNotFoundException()
        );

        e.setDepartmentId(d.getId());

        return repository.save(e);
    }

    public void deleteEmployeeById(String id) {
        if (!repository.deleteById(
            inputMapper.toUuid(id)
        )) {
            throw new EmployeeNotFoundException();
        }
    }

    // Helpers
     
    public String generateEmployeeNumber() {
        long nextCount = repository.findAll()
            .stream()
            .count();
        int randomNumber = (int) (Math.random() * 9000) + 1000;
        String unique = String.format("EMP-%d-%04d", Year.now().getValue(), nextCount + randomNumber); 

        while (repository.existsByEmployeeNumber(unique)) {
            randomNumber = (int) (Math.random() * 9000) + 1000;
            unique = String.format("EMP-%d-%04d", Year.now().getValue(), nextCount + randomNumber);
        }

        return unique;
    } 
}
