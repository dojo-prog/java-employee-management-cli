package com.doj0.repository.employee;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

import com.doj0.domain.enums.sorting.SortOrder;
import com.doj0.domain.model.Employee;
import com.doj0.dto.employee.application.FilterEmployeeDto;
import com.doj0.mapper.file.EmployeeFileMapper;
import com.doj0.repository.FileRepository;
import com.doj0.sorting.EmployeeSorter;
import com.doj0.specification.EmployeeSpecification;

public class FileEmployeeRepository
    extends  FileRepository
    implements EmployeeRepository {

    private final Path path = Paths.get("data/employees.csv");
    private final Path temp = path.resolveSibling("employees.tmp");
    private final String FILE_HEADER = "id,employeeNumber,fname,lname,email,phoneNumber,employmentType,employmentStatus,departmentId,dateHired,createdAt,updatedAt";

    private final EmployeeFileMapper fileMapper;
    private final EmployeeSpecification specification;

    public FileEmployeeRepository(
        EmployeeFileMapper fileMapper,
        EmployeeSpecification specification
    ) {
        this.fileMapper = fileMapper;
        this.specification = specification;
        initalize(path, FILE_HEADER, "Employee");
    }

    public Map<UUID, Employee> loadEmployees() {
        try (BufferedReader reader = Files.newBufferedReader(path)) {

            String line; 
            reader.readLine();

            Map<UUID, Employee> employees = new HashMap<>();

            while ((line = reader.readLine()) != null) {
                Employee e = fileMapper.toEmployee(line);
                employees.put(e.getId(), e);
            }

            return employees;

        } catch (IOException e) {
            throw new IllegalArgumentException(
                "Unable to read/load employees",
                e
            );
        }
    }

    public void saveEmployees(Map<UUID, Employee> employees) {
        try {
            Files.createDirectories(path.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(
                temp,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
            )) {

                writer.write(FILE_HEADER);
                writer.newLine();

                for (Employee e : employees.values()) {
                    writer.write(
                        fileMapper.toCsvRow(e)
                    );
                }
            }

            moveTempToMain(temp, path);

        } catch (IOException e) {
            throw new IllegalArgumentException(
                "Unable to write/save employees",
                e
            );
        }
    }     

    @Override
    public Employee save(Employee employee) {
        Map<UUID, Employee> employees = loadEmployees();
        employees.put(employee.getId(), employee);
        saveEmployees(employees);
        return employee;
    }

    @Override
    public List<Employee> findAll() {
        return loadEmployees()
            .values()
            .stream()
            .sorted(
                EmployeeSorter.BY_CREATED_AT
                    .reversed()
            )
            .toList();
    }

    @Override
    public List<Employee> findByDepartmentId(UUID departmentId) {
        return findAll()
            .stream()
            .filter(
                specification.belongsToDepartment(
                    departmentId
                )
            )
            .toList();
    }

    @Override
    public List<Employee> find(FilterEmployeeDto filters) {
        
        Predicate<Employee> predicate = e -> true; 
        Comparator<Employee> comparator 
            = EmployeeSorter.BY_CREATED_AT.reversed();

        if (filters.getSearch() != null) {
            predicate = predicate.and(
                specification.containsKeyword(filters.getSearch())
            );
        }

        if (filters.getEmploymentType() != null) {
            predicate = predicate.and(
                specification.belongsToEmploymentType(filters.getEmploymentType())
            );
        }

        if (filters.getEmploymentStatus() != null) {
            predicate = predicate.and(
                specification.belongsToEmploymentStatus(filters.getEmploymentStatus())
            );
        }

        if (filters.getDepartmentId() != null) {
            predicate = predicate.and(
                specification.belongsToDepartment(filters.getDepartmentId())
            );
        }

        if (filters.getMinHiredDate() != null) {
            predicate = predicate.and(
                specification.meetsMinHireDate(filters.getMinHiredDate())
            );
        }

        if (filters.getMaxHiredDate() != null) {
            predicate = predicate.and(
                specification.meetsMaxHireDate(filters.getMaxHiredDate())
            );
        }

        if (filters.getSortBy() != null) {
            comparator = filters.getSortBy().getSorter();
        } 

        if (filters.getSortOrder() != null &&
            filters.getSortOrder() == SortOrder.DESC    
        ) {
            comparator = comparator.reversed();
        }
        
        return findAll()
            .stream()
            .filter(predicate)
            .sorted(comparator)
            .toList();
    }

    @Override
    public Optional<Employee> findById(UUID id) {
        return findAll()
            .stream()
            .filter(specification.matchesId(id))
            .findFirst();
    }

    @Override
    public boolean deleteById(UUID id) {
        Map<UUID, Employee> employees = loadEmployees();
        Employee removed = employees.remove(id);
        saveEmployees(employees);
        
        if (removed == null) {
            return false;
        }

        return true;
    }

    @Override
    public boolean existsById(UUID id) {
        return findAll()
            .stream()
            .anyMatch(
                specification.matchesId(id)
            );
    }

    @Override
    public boolean existsByEmployeeNumber(String employeeNumber) {
        return findAll()
            .stream()
            .anyMatch(
                specification.matchesEmpNumber(
                    employeeNumber
                )
            );
    }

    @Override
    public boolean existsByName(String firstName, String lastName) {
        return findAll()
            .stream()
            .anyMatch(
                specification.matchesName(
                    firstName, 
                    lastName
                )
            );
    }

    @Override
    public boolean existsByEmail(String email) {
        return findAll()
            .stream()
            .anyMatch(
                specification.matchesEmail(
                    email
                )
            );
    }

}
