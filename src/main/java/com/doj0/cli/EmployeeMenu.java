package com.doj0.cli;

import static com.doj0.cli.ConsoleFormatter.printEmployee;
import static com.doj0.cli.ConsoleFormatter.printEmployeeTable;
import static com.doj0.cli.ConsoleFormatter.printError;
import static com.doj0.cli.ConsoleFormatter.printHeader;
import static com.doj0.cli.ConsoleFormatter.printMenuOption;
import static com.doj0.cli.ConsoleFormatter.printSuccess;

import java.util.List;

import com.doj0.domain.enums.EmploymentStatus;
import com.doj0.domain.enums.EmploymentType;
import com.doj0.domain.model.Employee;
import com.doj0.dto.employee.input.RegisterEmployeeInputDto;
import com.doj0.dto.employee.input.UpdateEmployeeInputDto;
import com.doj0.exception.DepartmentNotFoundException;
import com.doj0.exception.DuplicateEmployeeException;
import com.doj0.exception.EmployeeNotFoundException;
import com.doj0.service.EmployeeService;

public class EmployeeMenu {

    private final EmployeeService service;
    private final InputReader input;

    public EmployeeMenu(
        EmployeeService service,
        InputReader input
    ) {
        this.service = service;
        this.input = input;
    }

    public void run() {
        while (true) {
            printHeader("Employee Management");
            printMenuOption(1, "List employees");
            printMenuOption(2, "Find employee by ID");
            printMenuOption(3, "Find employees by department");
            printMenuOption(4, "Register employee");
            printMenuOption(5, "Update employee");
            printMenuOption(6, "Transfer employee to department");
            printMenuOption(7, "Delete employee");
            printMenuOption(0, "Back");

            Integer choice = input.readMenuChoice(
                "Select an option: ",
                0,
                7
            );

            if (choice == null || choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1 -> listEmployees();
                    case 2 -> findEmployeeById();
                    case 3 -> findEmployeesByDepartment();
                    case 4 -> registerEmployee();
                    case 5 -> updateEmployee();
                    case 6 -> transferEmployee();
                    case 7 -> deleteEmployee();
                    default -> {
                    }
                }
            } catch (EmployeeNotFoundException
                     | DepartmentNotFoundException
                     | DuplicateEmployeeException
                     | IllegalArgumentException e) {
                printError(e.getMessage());
            }
        }
    }

    private void listEmployees() {
        List<Employee> employees = service.getAllEmployees();
        printEmployeeTable(employees);
    }

    private void findEmployeeById() {
        String id = input.readRequiredString("Employee ID: ");

        if (id == null) {
            return;
        }

        printEmployee(service.getEmployeeById(id));
    }

    private void findEmployeesByDepartment() {
        String departmentId = input.readRequiredString("Department ID: ");

        if (departmentId == null) {
            return;
        }

        List<Employee> employees =
            service.getEmployeesByDepartment(departmentId);
        printEmployeeTable(employees);
    }

    private void registerEmployee() {
        String firstName = input.readRequiredString("First name: ");

        if (firstName == null) {
            return;
        }

        String lastName = input.readRequiredString("Last name: ");

        if (lastName == null) {
            return;
        }

        String email = input.readRequiredString("Email: ");

        if (email == null) {
            return;
        }

        String phoneNumber = input.readRequiredString("Phone number: ");

        if (phoneNumber == null) {
            return;
        }

        EmploymentType employmentType = input.readEnum(
            "Employment type",
            EmploymentType.class
        );

        if (employmentType == null) {
            return;
        }

        EmploymentStatus employmentStatus = input.readEnum(
            "Employment status",
            EmploymentStatus.class
        );

        if (employmentStatus == null) {
            return;
        }

        String departmentId = input.readRequiredString("Department ID: ");

        if (departmentId == null) {
            return;
        }

        String dateHired = input.readRequiredString(
            "Date hired (YYYY-MM-DD): "
        );

        if (dateHired == null) {
            return;
        }

        RegisterEmployeeInputDto dto = new RegisterEmployeeInputDto(
            firstName,
            lastName,
            email,
            phoneNumber,
            employmentType.name(),
            employmentStatus.name(),
            departmentId,
            dateHired
        );

        Employee employee = service.registerEmployee(dto);
        printSuccess("Employee registered.");
        printEmployee(employee);
    }

    private void updateEmployee() {
        String id = input.readRequiredString("Employee ID: ");

        if (id == null) {
            return;
        }

        String firstName = input.readOptionalString(
            "New first name (blank to keep): "
        );
        String lastName = input.readOptionalString(
            "New last name (blank to keep): "
        );
        String email = input.readOptionalString(
            "New email (blank to keep): "
        );
        String phoneNumber = input.readOptionalString(
            "New phone number (blank to keep): "
        );
        EmploymentType employmentType = input.readOptionalEnum(
            "New employment type",
            EmploymentType.class
        );
        EmploymentStatus employmentStatus = input.readOptionalEnum(
            "New employment status",
            EmploymentStatus.class
        );
        String dateHired = input.readOptionalString(
            "New date hired (YYYY-MM-DD, blank to keep): "
        );

        UpdateEmployeeInputDto dto = new UpdateEmployeeInputDto();
        dto.setFirstName(firstName);
        dto.setLastName(lastName);
        dto.setEmail(email);
        dto.setPhoneNumber(phoneNumber);
        dto.setEmploymentType(
            employmentType == null ? null : employmentType.name()
        );
        dto.setEmploymentStatus(
            employmentStatus == null ? null : employmentStatus.name()
        );
        dto.setDateHired(dateHired);

        Employee employee = service.updateEmployee(id, dto);
        printSuccess("Employee updated.");
        printEmployee(employee);
    }

    private void transferEmployee() {
        String employeeId = input.readRequiredString("Employee ID: ");

        if (employeeId == null) {
            return;
        }

        String departmentId = input.readRequiredString(
            "New department ID: "
        );

        if (departmentId == null) {
            return;
        }

        Employee employee = service.transferDepartment(
            employeeId,
            departmentId
        );
        printSuccess("Employee transferred.");
        printEmployee(employee);
    }

    private void deleteEmployee() {
        String id = input.readRequiredString("Employee ID: ");

        if (id == null) {
            return;
        }

        Boolean confirm = input.readYesNo(
            "Delete this employee? (y/n): "
        );

        if (confirm == null || !confirm) {
            return;
        }

        service.deleteEmployeeById(id);
        printSuccess("Employee deleted.");
    }
}
