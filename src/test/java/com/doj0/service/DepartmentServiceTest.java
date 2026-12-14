package com.doj0.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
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

import com.doj0.domain.model.Department;
import com.doj0.dto.department.application.FilterDepartmentDto;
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

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    private static final UUID DEPARTMENT_ID =
        UUID.fromString("22222222-2222-2222-2222-222222222222");

    private static final LocalDateTime NOW =
        LocalDateTime.of(2026, 1, 15, 10, 0);
    private static final Clock CLOCK =
        Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    @Mock
    private DepartmentRepository repository;

    @Mock
    private DepartmentInputMapper inputMapper;

    @Mock
    private DepartmentValidator validator;

    private DepartmentService service;

    @BeforeEach
    void setUp() {
        service = new DepartmentService(
            repository,
            inputMapper,
            validator,
            CLOCK
        );
    }

    @Test
    void getAllDepartmentsDelegatesToRepository() {
        Department expected = department();

        when(repository.findAll()).thenReturn(List.of(expected));

        assertEquals(List.of(expected), service.getAllDepartments());
    }

    @Test
    void getDepartmentsMapsFilterAndDelegatesToRepository() {
        Department expected = department();
        FilterDepartmentInputDto input = emptyFilterInput();
        FilterDepartmentDto filter = emptyFilterDto();

        when(inputMapper.toFilterDto(input)).thenReturn(filter);
        when(repository.find(filter)).thenReturn(List.of(expected));

        assertEquals(List.of(expected), service.getDepartments(input));
    }

    @Test
    void getDepartmentByIdReturnsDepartmentWhenFound() {
        Department expected = department();

        when(inputMapper.toUuid(DEPARTMENT_ID.toString()))
            .thenReturn(DEPARTMENT_ID);
        when(repository.findById(DEPARTMENT_ID))
            .thenReturn(Optional.of(expected));

        assertSame(
            expected,
            service.getDepartmentById(DEPARTMENT_ID.toString())
        );
    }

    @Test
    void getDepartmentByIdThrowsWhenNotFound() {
        when(inputMapper.toUuid(DEPARTMENT_ID.toString()))
            .thenReturn(DEPARTMENT_ID);
        when(repository.findById(DEPARTMENT_ID))
            .thenReturn(Optional.empty());

        assertThrows(
            DepartmentNotFoundException.class,
            () -> service.getDepartmentById(DEPARTMENT_ID.toString())
        );
    }

    @Test
    void registerDepartmentSavesValidatedDepartment() {
        RegisterDepartmentInputDto input = registerInput();
        RegisterDepartmentDto dto = registerDto();

        when(inputMapper.toRegisterDto(input)).thenReturn(dto);
        when(repository.existsByName(dto.getName())).thenReturn(false);
        when(repository.findAll()).thenReturn(List.of());
        when(repository.save(any(Department.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Department result = service.registerDepartment(input);

        ArgumentCaptor<Department> captor =
            ArgumentCaptor.forClass(Department.class);
        verify(repository).save(captor.capture());

        Department saved = captor.getValue();

        assertSame(saved, result);
        assertNotNull(saved.getId());
        assertTrue(saved.getDepartmentCode().matches("DEP-ENG-\\d{4}-0001"));
        assertEquals("Engineering", saved.getName());
        assertEquals("Builds software", saved.getDescription());
        assertTrue(saved.isActive());
        assertEquals(NOW, saved.getCreatedAt());
        assertNull(saved.getUpdatedAt());
        verify(validator).validateRegisterInput(input);
    }

    @Test
    void registerDepartmentThrowsWhenNameAlreadyExists() {
        RegisterDepartmentInputDto input = registerInput();
        RegisterDepartmentDto dto = registerDto();

        when(inputMapper.toRegisterDto(input)).thenReturn(dto);
        when(repository.existsByName(dto.getName())).thenReturn(true);

        assertThrows(
            DuplicateDepartmentException.class,
            () -> service.registerDepartment(input)
        );

        verify(repository, never()).save(any(Department.class));
    }

    @Test
    void registerDepartmentPropagatesValidationFailure() {
        RegisterDepartmentInputDto input = registerInput();

        doThrow(new IllegalArgumentException("Department name is required"))
            .when(validator)
            .validateRegisterInput(input);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.registerDepartment(input)
        );

        verifyNoInteractions(inputMapper, repository);
    }

    @Test
    void updateDepartmentUpdatesOnlyProvidedFields() {
        Department existing = department();
        UpdateDepartmentInputDto input =
            new UpdateDepartmentInputDto("Engineering & QA", "Updated", null);
        UpdateDepartmentDto dto =
            new UpdateDepartmentDto("Engineering & QA", "Updated", null);

        when(inputMapper.toUuid(DEPARTMENT_ID.toString()))
            .thenReturn(DEPARTMENT_ID);
        when(repository.findById(DEPARTMENT_ID))
            .thenReturn(Optional.of(existing));
        when(inputMapper.toUpdateDto(input)).thenReturn(dto);
        when(repository.existsByName("Engineering & QA")).thenReturn(false);
        when(repository.save(existing)).thenReturn(existing);

        Department result = service.updateDepartment(
            DEPARTMENT_ID.toString(),
            input
        );

        assertSame(existing, result);
        assertEquals("Engineering & QA", existing.getName());
        assertEquals("Updated", existing.getDescription());
        assertTrue(existing.isActive());
        assertEquals("DEP-ENG-2026-0001", existing.getDepartmentCode());
        verify(validator).validateUpdateInput(input);
        verify(repository).save(existing);
    }

    @Test
    void updateDepartmentThrowsWhenDepartmentNotFound() {
        UpdateDepartmentInputDto input =
            new UpdateDepartmentInputDto("Engineering & QA", null, null);

        when(inputMapper.toUuid(DEPARTMENT_ID.toString()))
            .thenReturn(DEPARTMENT_ID);
        when(repository.findById(DEPARTMENT_ID))
            .thenReturn(Optional.empty());

        assertThrows(
            DepartmentNotFoundException.class,
            () -> service.updateDepartment(DEPARTMENT_ID.toString(), input)
        );

        verifyNoInteractions(validator);
        verify(repository, never()).save(any(Department.class));
    }

    @Test
    void updateDepartmentThrowsWhenNameAlreadyExists() {
        Department existing = department();
        UpdateDepartmentInputDto input =
            new UpdateDepartmentInputDto("Engineering & QA", null, null);

        UpdateDepartmentDto dto =
            new UpdateDepartmentDto("Engineering & QA", null, null);

        when(inputMapper.toUuid(DEPARTMENT_ID.toString()))
            .thenReturn(DEPARTMENT_ID);
        when(repository.findById(DEPARTMENT_ID))
            .thenReturn(Optional.of(existing));
        when(inputMapper.toUpdateDto(input)).thenReturn(dto);
        when(repository.existsByName("Engineering & QA")).thenReturn(true);

        assertThrows(
            DuplicateDepartmentException.class,
            () -> service.updateDepartment(DEPARTMENT_ID.toString(), input)
        );

        verify(repository, never()).save(any(Department.class));
    }

    @Test
    void updateDepartmentPropagatesValidationFailure() {
        Department existing = department();
        UpdateDepartmentInputDto input =
            new UpdateDepartmentInputDto(null, null, null);

        when(inputMapper.toUuid(DEPARTMENT_ID.toString()))
            .thenReturn(DEPARTMENT_ID);
        when(repository.findById(DEPARTMENT_ID))
            .thenReturn(Optional.of(existing));
        doThrow(new IllegalArgumentException("At least one field must be provided"))
            .when(validator)
            .validateUpdateInput(input);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.updateDepartment(DEPARTMENT_ID.toString(), input)
        );

        verify(inputMapper, never()).toUpdateDto(any());
        verify(repository, never()).save(any(Department.class));
    }

    @Test
    void deleteDepartmentByIdSucceedsWhenRepositoryDeletes() {
        when(inputMapper.toUuid(DEPARTMENT_ID.toString()))
            .thenReturn(DEPARTMENT_ID);
        when(repository.deleteById(DEPARTMENT_ID)).thenReturn(true);

        assertDoesNotThrow(
            () -> service.deleteDepartmentById(DEPARTMENT_ID.toString())
        );

        verify(repository).deleteById(DEPARTMENT_ID);
    }

    @Test
    void deleteDepartmentByIdThrowsWhenRepositoryDoesNotDelete() {
        when(inputMapper.toUuid(DEPARTMENT_ID.toString()))
            .thenReturn(DEPARTMENT_ID);
        when(repository.deleteById(DEPARTMENT_ID)).thenReturn(false);

        assertThrows(
            DepartmentNotFoundException.class,
            () -> service.deleteDepartmentById(DEPARTMENT_ID.toString())
        );
    }

    private Department department() {
        return new Department(
            DEPARTMENT_ID,
            "DEP-ENG-2026-0001",
            "Engineering",
            "Builds software",
            true,
            NOW.minusDays(1),
            null
        );
    }

    private RegisterDepartmentInputDto registerInput() {
        return new RegisterDepartmentInputDto(
            "Engineering",
            "Builds software",
            true
        );
    }

    private RegisterDepartmentDto registerDto() {
        return new RegisterDepartmentDto(
            "Engineering",
            "Builds software",
            true
        );
    }

    private FilterDepartmentInputDto emptyFilterInput() {
        return new FilterDepartmentInputDto(null, null, null, null);
    }

    private FilterDepartmentDto emptyFilterDto() {
        return new FilterDepartmentDto(null, null, null, null);
    }
}
