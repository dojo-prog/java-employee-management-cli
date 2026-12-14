package com.doj0.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.doj0.domain.enums.EmploymentStatus;
import com.doj0.domain.enums.EmploymentType;
import com.doj0.domain.model.Department;
import com.doj0.domain.model.Employee;
import com.doj0.dto.employee.application.FilterEmployeeDto;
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

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    private static final UUID EMPLOYEE_ID =
        UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID DEPARTMENT_ID =
        UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID TRANSFER_DEPARTMENT_ID =
        UUID.fromString("33333333-3333-3333-3333-333333333333");

    private static final LocalDateTime NOW =
        LocalDateTime.of(2026, 1, 15, 10, 0);
    private static final Clock CLOCK =
        Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    @Mock
    private EmployeeRepository repository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmployeeInputMapper inputMapper;

    @Mock
    private EmployeeValidator validator;

    private EmployeeService service;

    @BeforeEach
    void setUp() {
        service = new EmployeeService(
            repository,
            departmentRepository,
            inputMapper,
            validator,
            CLOCK
        );
    }

    @Test
    void getAllEmployeesDelegatesToRepository() {
        Employee expected = employee();

        when(repository.findAll()).thenReturn(List.of(expected));

        assertEquals(List.of(expected), service.getAllEmployees());
    }

    @Test
    void getEmployeesMapsFilterAndDelegatesToRepository() {
        Employee expected = employee();
        FilterEmployeeInputDto input = emptyFilterInput();
        FilterEmployeeDto filter = emptyFilterDto();

        when(inputMapper.toFilterDto(input)).thenReturn(filter);
        when(repository.find(filter)).thenReturn(List.of(expected));

        assertEquals(List.of(expected), service.getEmployees(input));
    }

    @Test
    void getEmployeesByDepartmentMapsIdAndDelegatesToRepository() {
        Employee expected = employee();

        when(inputMapper.toUuid(DEPARTMENT_ID.toString()))
            .thenReturn(DEPARTMENT_ID);
        when(repository.findByDepartmentId(DEPARTMENT_ID))
            .thenReturn(List.of(expected));

        assertEquals(
            List.of(expected),
            service.getEmployeesByDepartment(DEPARTMENT_ID.toString())
        );
    }

    @Test
    void getEmployeeByIdReturnsEmployeeWhenFound() {
        Employee expected = employee();

        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(repository.findById(EMPLOYEE_ID))
            .thenReturn(Optional.of(expected));

        assertSame(expected, service.getEmployeeById(EMPLOYEE_ID.toString()));
    }

    @Test
    void getEmployeeByIdThrowsWhenNotFound() {
        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(repository.findById(EMPLOYEE_ID))
            .thenReturn(Optional.empty());

        assertThrows(
            EmployeeNotFoundException.class,
            () -> service.getEmployeeById(EMPLOYEE_ID.toString())
        );
    }

    @Test
    void registerEmployeeSavesValidatedEmployee() {
        RegisterEmployeeInputDto input = registerInput();
        RegisterEmployeeDto dto = registerDto();

        when(inputMapper.toRegisterDto(input)).thenReturn(dto);
        when(repository.existsByName(dto.getFirstName(), dto.getLastName()))
            .thenReturn(false);
        when(repository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(repository.findAll()).thenReturn(List.of());
        when(repository.existsByEmployeeNumber(anyString())).thenReturn(false);
        when(repository.save(any(Employee.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Employee result = service.registerEmployee(input);

        ArgumentCaptor<Employee> captor =
            ArgumentCaptor.forClass(Employee.class);
        verify(repository).save(captor.capture());

        Employee saved = captor.getValue();

        assertSame(saved, result);
        assertNotNull(saved.getId());
        assertTrue(saved.getEmployeeNumber().matches("EMP-\\d{4}-\\d{4}"));
        assertEquals("Jane", saved.getFirstName());
        assertEquals("Doe", saved.getLastName());
        assertEquals("jane.doe@example.com", saved.getEmail());
        assertEquals("09171234567", saved.getPhoneNumber());
        assertEquals(EmploymentType.FULL_TIME, saved.getEmploymentType());
        assertEquals(EmploymentStatus.ACTIVE, saved.getEmploymentStatus());
        assertEquals(DEPARTMENT_ID, saved.getDepartmentId());
        assertEquals(LocalDate.of(2024, 1, 15), saved.getDateHired());
        assertEquals(NOW, saved.getCreatedAt());
        assertNull(saved.getUpdatedAt());
        verify(validator).validateRegisterInput(input);
    }

    @Test
    void registerEmployeeThrowsWhenNameAlreadyExists() {
        RegisterEmployeeInputDto input = registerInput();
        RegisterEmployeeDto dto = registerDto();

        when(inputMapper.toRegisterDto(input)).thenReturn(dto);
        when(repository.existsByName(dto.getFirstName(), dto.getLastName()))
            .thenReturn(true);

        assertThrows(
            DuplicateEmployeeException.class,
            () -> service.registerEmployee(input)
        );

        verify(repository, never()).save(any(Employee.class));
        verify(repository, never()).existsByEmail(anyString());
    }

    @Test
    void registerEmployeeThrowsWhenEmailAlreadyExists() {
        RegisterEmployeeInputDto input = registerInput();
        RegisterEmployeeDto dto = registerDto();

        when(inputMapper.toRegisterDto(input)).thenReturn(dto);
        when(repository.existsByName(dto.getFirstName(), dto.getLastName()))
            .thenReturn(false);
        when(repository.existsByEmail(dto.getEmail())).thenReturn(true);

        assertThrows(
            DuplicateEmployeeException.class,
            () -> service.registerEmployee(input)
        );

        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void registerEmployeePropagatesValidationFailure() {
        RegisterEmployeeInputDto input = registerInput();

        doThrow(new IllegalArgumentException("First name is required"))
            .when(validator)
            .validateRegisterInput(input);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.registerEmployee(input)
        );

        verifyNoInteractions(inputMapper, repository);
    }

    @Test
    void updateEmployeeUpdatesOnlyProvidedFields() {
        Employee existing = employee();
        UpdateEmployeeInputDto input = new UpdateEmployeeInputDto();
        input.setFirstName("Janet");
        input.setEmail("janet@example.com");

        UpdateEmployeeDto dto = new UpdateEmployeeDto(
            "Janet",
            null,
            "janet@example.com",
            null,
            null,
            null,
            null
        );

        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(repository.findById(EMPLOYEE_ID))
            .thenReturn(Optional.of(existing));
        when(inputMapper.toUpdateDto(input)).thenReturn(dto);
        when(repository.existsByName("Janet", "Doe")).thenReturn(false);
        when(repository.existsByEmail("janet@example.com"))
            .thenReturn(false);
        when(repository.save(existing)).thenReturn(existing);

        Employee result =
            service.updateEmployee(EMPLOYEE_ID.toString(), input);

        assertSame(existing, result);
        assertEquals("Janet", existing.getFirstName());
        assertEquals("Doe", existing.getLastName());
        assertEquals("janet@example.com", existing.getEmail());
        assertEquals("09171234567", existing.getPhoneNumber());
        assertEquals(EmploymentType.FULL_TIME, existing.getEmploymentType());
        assertEquals(EmploymentStatus.ACTIVE, existing.getEmploymentStatus());
        verify(validator).validateUpdateInput(input);
        verify(repository).save(existing);
    }

    @Test
    void updateEmployeeThrowsWhenEmployeeNotFound() {
        UpdateEmployeeInputDto input = new UpdateEmployeeInputDto();
        input.setFirstName("Janet");

        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(repository.findById(EMPLOYEE_ID))
            .thenReturn(Optional.empty());

        assertThrows(
            EmployeeNotFoundException.class,
            () -> service.updateEmployee(EMPLOYEE_ID.toString(), input)
        );

        verifyNoInteractions(validator);
        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void updateEmployeeThrowsWhenNameAlreadyExists() {
        Employee existing = employee();
        UpdateEmployeeInputDto input = new UpdateEmployeeInputDto();
        input.setFirstName("Janet");

        UpdateEmployeeDto dto = new UpdateEmployeeDto(
            "Janet",
            null,
            null,
            null,
            null,
            null,
            null
        );

        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(repository.findById(EMPLOYEE_ID))
            .thenReturn(Optional.of(existing));
        when(inputMapper.toUpdateDto(input)).thenReturn(dto);
        when(repository.existsByName("Janet", "Doe")).thenReturn(true);

        assertThrows(
            DuplicateEmployeeException.class,
            () -> service.updateEmployee(EMPLOYEE_ID.toString(), input)
        );

        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void updateEmployeeThrowsWhenEmailAlreadyExists() {
        Employee existing = employee();
        UpdateEmployeeInputDto input = new UpdateEmployeeInputDto();
        input.setEmail("janet@example.com");

        UpdateEmployeeDto dto = new UpdateEmployeeDto(
            null,
            null,
            "janet@example.com",
            null,
            null,
            null,
            null
        );

        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(repository.findById(EMPLOYEE_ID))
            .thenReturn(Optional.of(existing));
        when(inputMapper.toUpdateDto(input)).thenReturn(dto);
        when(repository.existsByEmail("janet@example.com"))
            .thenReturn(true);

        assertThrows(
            DuplicateEmployeeException.class,
            () -> service.updateEmployee(EMPLOYEE_ID.toString(), input)
        );

        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void updateEmployeePropagatesValidationFailure() {
        Employee existing = employee();
        UpdateEmployeeInputDto input = new UpdateEmployeeInputDto();

        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(repository.findById(EMPLOYEE_ID))
            .thenReturn(Optional.of(existing));
        doThrow(new IllegalArgumentException("At least one field must be provided"))
            .when(validator)
            .validateUpdateInput(input);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.updateEmployee(EMPLOYEE_ID.toString(), input)
        );

        verify(inputMapper, never()).toUpdateDto(any());
        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void transferDepartmentUpdatesDepartmentAndSaves() {
        Employee existing = employee();
        Department department = department(TRANSFER_DEPARTMENT_ID);

        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(inputMapper.toUuid(TRANSFER_DEPARTMENT_ID.toString()))
            .thenReturn(TRANSFER_DEPARTMENT_ID);
        when(repository.findById(EMPLOYEE_ID))
            .thenReturn(Optional.of(existing));
        when(departmentRepository.findById(TRANSFER_DEPARTMENT_ID))
            .thenReturn(Optional.of(department));
        when(repository.save(existing)).thenReturn(existing);

        Employee result = service.transferDepartment(
            EMPLOYEE_ID.toString(),
            TRANSFER_DEPARTMENT_ID.toString()
        );

        assertSame(existing, result);
        assertEquals(TRANSFER_DEPARTMENT_ID, existing.getDepartmentId());
        verify(repository).save(existing);
    }

    @Test
    void transferDepartmentThrowsWhenEmployeeNotFound() {
        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(repository.findById(EMPLOYEE_ID))
            .thenReturn(Optional.empty());

        assertThrows(
            EmployeeNotFoundException.class,
            () -> service.transferDepartment(
                EMPLOYEE_ID.toString(),
                TRANSFER_DEPARTMENT_ID.toString()
            )
        );

        verifyNoInteractions(departmentRepository);
        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void transferDepartmentThrowsWhenDepartmentNotFound() {
        Employee existing = employee();

        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(inputMapper.toUuid(TRANSFER_DEPARTMENT_ID.toString()))
            .thenReturn(TRANSFER_DEPARTMENT_ID);
        when(repository.findById(EMPLOYEE_ID))
            .thenReturn(Optional.of(existing));
        when(departmentRepository.findById(TRANSFER_DEPARTMENT_ID))
            .thenReturn(Optional.empty());

        assertThrows(
            DepartmentNotFoundException.class,
            () -> service.transferDepartment(
                EMPLOYEE_ID.toString(),
                TRANSFER_DEPARTMENT_ID.toString()
            )
        );

        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void deleteEmployeeByIdSucceedsWhenRepositoryDeletes() {
        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(repository.deleteById(EMPLOYEE_ID)).thenReturn(true);

        assertDoesNotThrow(
            () -> service.deleteEmployeeById(EMPLOYEE_ID.toString())
        );

        verify(repository).deleteById(EMPLOYEE_ID);
    }

    @Test
    void deleteEmployeeByIdThrowsWhenRepositoryDoesNotDelete() {
        when(inputMapper.toUuid(EMPLOYEE_ID.toString()))
            .thenReturn(EMPLOYEE_ID);
        when(repository.deleteById(EMPLOYEE_ID)).thenReturn(false);

        assertThrows(
            EmployeeNotFoundException.class,
            () -> service.deleteEmployeeById(EMPLOYEE_ID.toString())
        );
    }

    @Test
    void generateEmployeeNumberUsesExpectedFormat() {
        when(repository.findAll()).thenReturn(List.of());
        when(repository.existsByEmployeeNumber(anyString())).thenReturn(false);

        String employeeNumber = service.generateEmployeeNumber();

        assertTrue(employeeNumber.matches("EMP-\\d{4}-\\d{4}"));
    }

    @Test
    void generateEmployeeNumberRetriesWhenNumberAlreadyExists() {
        when(repository.findAll()).thenReturn(List.of());
        when(repository.existsByEmployeeNumber(anyString()))
            .thenReturn(true, false);

        assertNotNull(service.generateEmployeeNumber());

        verify(repository, times(2)).existsByEmployeeNumber(anyString());
    }

    private Employee employee() {
        return new Employee(
            EMPLOYEE_ID,
            "EMP-2026-1234",
            "Jane",
            "Doe",
            "jane.doe@example.com",
            "09171234567",
            EmploymentType.FULL_TIME,
            EmploymentStatus.ACTIVE,
            DEPARTMENT_ID,
            LocalDate.of(2024, 1, 15),
            NOW.minusDays(1),
            null
        );
    }

    private Department department(UUID id) {
        return new Department(
            id,
            "DEP-ENG-2026-0001",
            "Engineering",
            "Builds software",
            true,
            NOW.minusDays(1),
            null
        );
    }

    private RegisterEmployeeInputDto registerInput() {
        return new RegisterEmployeeInputDto(
            "Jane",
            "Doe",
            "jane.doe@example.com",
            "09171234567",
            "FULL_TIME",
            "ACTIVE",
            DEPARTMENT_ID.toString(),
            "2024-01-15"
        );
    }

    private RegisterEmployeeDto registerDto() {
        return new RegisterEmployeeDto(
            "Jane",
            "Doe",
            "jane.doe@example.com",
            "09171234567",
            EmploymentType.FULL_TIME,
            EmploymentStatus.ACTIVE,
            DEPARTMENT_ID,
            LocalDate.of(2024, 1, 15)
        );
    }

    private FilterEmployeeInputDto emptyFilterInput() {
        return new FilterEmployeeInputDto(
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );
    }

    private FilterEmployeeDto emptyFilterDto() {
        return new FilterEmployeeDto(
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );
    }
}
