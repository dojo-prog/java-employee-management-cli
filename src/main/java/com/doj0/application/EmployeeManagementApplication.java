package com.doj0.application;

import java.time.Clock;

import com.doj0.cli.ConsoleFormatter;
import com.doj0.cli.DepartmentMenu;
import com.doj0.cli.EmployeeMenu;
import com.doj0.cli.InputReader;
import com.doj0.mapper.file.DepartmentFileMapper;
import com.doj0.mapper.file.EmployeeFileMapper;
import com.doj0.mapper.input.DepartmentInputMapper;
import com.doj0.mapper.input.EmployeeInputMapper;
import com.doj0.repository.department.DepartmentRepository;
import com.doj0.repository.department.FileDepartmentRepository;
import com.doj0.repository.employee.EmployeeRepository;
import com.doj0.repository.employee.FileEmployeeRepository;
import com.doj0.service.DepartmentService;
import com.doj0.service.EmployeeService;
import com.doj0.specification.DepartmentSpecification;
import com.doj0.specification.EmployeeSpecification;
import com.doj0.validation.DepartmentValidator;
import com.doj0.validation.EmployeeValidator;

public class EmployeeManagementApplication {

    public static void start() {
        Clock clock = Clock.systemDefaultZone();

        DepartmentRepository departmentRepository =
            new FileDepartmentRepository(
                new DepartmentFileMapper(),
                new DepartmentSpecification()
            );

        EmployeeRepository employeeRepository =
            new FileEmployeeRepository(
                new EmployeeFileMapper(),
                new EmployeeSpecification()
            );

        DepartmentService departmentService = new DepartmentService(
            departmentRepository,
            new DepartmentInputMapper(),
            new DepartmentValidator(),
            clock
        );

        EmployeeService employeeService = new EmployeeService(
            employeeRepository,
            departmentRepository,
            new EmployeeInputMapper(),
            new EmployeeValidator(),
            clock
        );

        InputReader input = new InputReader();
        EmployeeMenu employeeMenu = new EmployeeMenu(
            employeeService,
            input
        );
        DepartmentMenu departmentMenu = new DepartmentMenu(
            departmentService,
            input
        );

        while (true) {
            ConsoleFormatter.printHeader("Employee Management System");
            ConsoleFormatter.printMenuOption(1, "Employee management");
            ConsoleFormatter.printMenuOption(2, "Department management");
            ConsoleFormatter.printMenuOption(0, "Exit");

            Integer choice = input.readMenuChoice(
                "Select an option: ",
                0,
                2
            );

            if (choice == null || choice == 0) {
                ConsoleFormatter.printSuccess("Goodbye.");
                return;
            }

            switch (choice) {
                case 1 -> employeeMenu.run();
                case 2 -> departmentMenu.run();
                default -> {
                }
            }
        }
    }
}
