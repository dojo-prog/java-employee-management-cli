package com.doj0.repository.department;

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
import com.doj0.domain.model.Department;
import com.doj0.dto.department.application.FilterDepartmentDto;
import com.doj0.mapper.file.DepartmentFileMapper;
import com.doj0.repository.FileRepository;
import com.doj0.sorting.DepartmentSorter;
import com.doj0.specification.DepartmentSpecification;

public class FileDepartmentRepository
    extends  FileRepository
    implements DepartmentRepository {

    private final Path path = Paths.get("data/departments.csv");
    private final Path temp = path.resolveSibling("departments.tmp");
    private final String FILE_HEADER = "id,code,name,description,active,createdAt,updatedAt";
    
    private final DepartmentFileMapper fileMapper;
    private final DepartmentSpecification specification; 

    public FileDepartmentRepository(
        DepartmentFileMapper fileMapper,
        DepartmentSpecification specification
    ) {
        this.fileMapper = fileMapper;
        this.specification = specification;
        initalize(path, FILE_HEADER, "Department");
    }

    public Map<UUID, Department> loadDepartments() {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            
            String line; 
            reader.readLine();

            Map<UUID, Department> departments = new HashMap<>();

            while ((line = reader.readLine()) != null) {
                Department d = fileMapper.toDepartment(line);
                departments.put(d.getId(), d);
            }

            return departments;

        } catch (IOException e) {
            throw new IllegalArgumentException(
                "Unable to read/load departments file",
                e
            );
        }
        
    }

    public void saveDepartments(Map<UUID, Department> departments) {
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

                for (Department d : departments.values()) {
                    writer.write(
                        fileMapper.toCsvRow(d)
                    );
                }
            }

            moveTempToMain(temp, path);

        } catch (IOException e) {
            throw new IllegalArgumentException(
                "Unable to write/save departments file",
                e
            );
        }
        
    }

    @Override
    public Department save(Department department) {
        Map<UUID, Department> departments = loadDepartments();
        departments.put(department.getId(), department);
        saveDepartments(departments);
        return department;
    }

    @Override
    public List<Department> findAll() {
        return loadDepartments()
            .values()
            .stream()
            .sorted(
                DepartmentSorter.BY_CREATED_AT.reversed()
            )
            .toList();
    }

    @Override
    public List<Department> find(FilterDepartmentDto filters) {
        
        Predicate<Department> predicate = d -> true; 
        Comparator<Department> comparator 
            = DepartmentSorter.BY_CREATED_AT.reversed();

        if (filters.getSearch() != null) {
            predicate = predicate.and(
                specification.containsKeyword(filters.getSearch())
            );
        }

        if (filters.getIsActive() != null) {
            predicate = predicate.and(
                specification.isActive()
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
    public Optional<Department> findById(UUID id) {
        return findAll()
            .stream()
            .filter(specification.matchesId(id))
            .findFirst();
    }

    @Override
    public boolean deleteById(UUID id) {
        Map<UUID, Department> departments 
            = loadDepartments();
        Department removed = departments.remove(id);
        saveDepartments(departments);

        if (removed == null) {
            return false;
        }

        return true;
    }

    @Override
    public boolean existsByName(String name) {
        return findAll()
            .stream()
            .anyMatch(specification.matchesName(name));
    }

    @Override
    public boolean existsByDepartmentCode(String departmentCode) {
        return findAll()
            .stream()
            .anyMatch(specification.matchesCode(departmentCode));
    }

        
}
