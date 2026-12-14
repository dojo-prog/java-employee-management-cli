package com.doj0.cli;

import static com.doj0.cli.ConsoleFormatter.printDepartment;
import static com.doj0.cli.ConsoleFormatter.printDepartmentTable;
import static com.doj0.cli.ConsoleFormatter.printError;
import static com.doj0.cli.ConsoleFormatter.printHeader;
import static com.doj0.cli.ConsoleFormatter.printMenuOption;
import static com.doj0.cli.ConsoleFormatter.printSuccess;

import java.util.List;

import com.doj0.domain.model.Department;
import com.doj0.dto.department.input.RegisterDepartmentInputDto;
import com.doj0.dto.department.input.UpdateDepartmentInputDto;
import com.doj0.exception.DepartmentNotFoundException;
import com.doj0.exception.DuplicateDepartmentException;
import com.doj0.service.DepartmentService;

public class DepartmentMenu {

    private final DepartmentService service;
    private final InputReader input;

    public DepartmentMenu(
        DepartmentService service,
        InputReader input
    ) {
        this.service = service;
        this.input = input;
    }

    public void run() {
        while (true) {
            printHeader("Department Management");
            printMenuOption(1, "List departments");
            printMenuOption(2, "Find department by ID");
            printMenuOption(3, "Register department");
            printMenuOption(4, "Update department");
            printMenuOption(5, "Delete department");
            printMenuOption(0, "Back");

            Integer choice = input.readMenuChoice(
                "Select an option: ",
                0,
                5
            );

            if (choice == null || choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1 -> listDepartments();
                    case 2 -> findDepartmentById();
                    case 3 -> registerDepartment();
                    case 4 -> updateDepartment();
                    case 5 -> deleteDepartment();
                    default -> {
                    }
                }
            } catch (DepartmentNotFoundException
                     | DuplicateDepartmentException
                     | IllegalArgumentException e) {
                printError(e.getMessage());
            }
        }
    }

    private void listDepartments() {
        List<Department> departments = service.getAllDepartments();
        printDepartmentTable(departments);
    }

    private void findDepartmentById() {
        String id = input.readRequiredString("Department ID: ");

        if (id == null) {
            return;
        }

        printDepartment(service.getDepartmentById(id));
    }

    private void registerDepartment() {
        String name = input.readRequiredString("Department name: ");

        if (name == null) {
            return;
        }

        String description = input.readOptionalString(
            "Description (optional): "
        );
        Boolean active = input.readYesNo("Active? (y/n): ");

        if (active == null) {
            return;
        }

        RegisterDepartmentInputDto dto = new RegisterDepartmentInputDto(
            name,
            description,
            active
        );

        Department department = service.registerDepartment(dto);
        printSuccess("Department registered.");
        printDepartment(department);
    }

    private void updateDepartment() {
        String id = input.readRequiredString("Department ID: ");

        if (id == null) {
            return;
        }

        String name = input.readOptionalString(
            "New name (blank to keep): "
        );
        String description = input.readOptionalString(
            "New description (blank to keep): "
        );
        Boolean active = input.readOptionalYesNo(
            "New active status (y/n, blank to keep): "
        );

        UpdateDepartmentInputDto dto = new UpdateDepartmentInputDto(
            name,
            description,
            active
        );

        Department department = service.updateDepartment(id, dto);
        printSuccess("Department updated.");
        printDepartment(department);
    }

    private void deleteDepartment() {
        String id = input.readRequiredString("Department ID: ");

        if (id == null) {
            return;
        }

        Boolean confirm = input.readYesNo(
            "Delete this department? (y/n): "
        );

        if (confirm == null || !confirm) {
            return;
        }

        service.deleteDepartmentById(id);
        printSuccess("Department deleted.");
    }
}
