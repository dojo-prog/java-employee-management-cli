package com.doj0.cli;

import java.util.List;

import com.doj0.domain.model.Department;
import com.doj0.domain.model.Employee;

public final class ConsoleFormatter {

    private ConsoleFormatter() {
    }

    public static void printHeader(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    public static void printMenuOption(int number, String label) {
        System.out.printf("  %d. %s%n", number, label);
    }

    public static void printDivider() {
        System.out.println(
            "----------------------------------------------------------------"
        );
    }

    public static void printSuccess(String message) {
        System.out.println("[OK] " + message);
    }

    public static void printError(String message) {
        System.out.println("[ERROR] " + message);
    }

    public static void printEmployee(Employee employee) {
        System.out.println();
        System.out.println("Employee Details");
        printDivider();
        System.out.println("ID             : " + safe(employee.getId()));
        System.out.println(
            "Employee No.   : " + safe(employee.getEmployeeNumber())
        );
        System.out.println("First name     : " + safe(employee.getFirstName()));
        System.out.println("Last name      : " + safe(employee.getLastName()));
        System.out.println("Email          : " + safe(employee.getEmail()));
        System.out.println(
            "Phone number   : " + safe(employee.getPhoneNumber())
        );
        System.out.println(
            "Employment type: " + safe(employee.getEmploymentType())
        );
        System.out.println(
            "Status         : " + safe(employee.getEmploymentStatus())
        );
        System.out.println(
            "Department ID  : " + safe(employee.getDepartmentId())
        );
        System.out.println(
            "Date hired     : " + safe(employee.getDateHired())
        );
        System.out.println(
            "Created at     : " + safe(employee.getCreatedAt())
        );
        System.out.println(
            "Updated at     : " + safe(employee.getUpdatedAt())
        );
    }

    public static void printEmployeeTable(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }

        System.out.printf(
            "%-36s %-14s %-24s %-28s %-12s %-8s %-36s %-10s%n",
            "ID",
            "Employee No.",
            "Name",
            "Email",
            "Type",
            "Status",
            "Department ID",
            "Date Hired"
        );
        printDivider();

        for (Employee employee : employees) {
            System.out.printf(
                "%-36s %-14s %-24s %-28s %-12s %-8s %-36s %-10s%n",
                safe(employee.getId()),
                safe(employee.getEmployeeNumber()),
                employeeName(employee),
                safe(employee.getEmail()),
                safe(employee.getEmploymentType()),
                safe(employee.getEmploymentStatus()),
                safe(employee.getDepartmentId()),
                safe(employee.getDateHired())
            );
        }
    }

    public static void printDepartment(Department department) {
        System.out.println();
        System.out.println("Department Details");
        printDivider();
        System.out.println("ID          : " + safe(department.getId()));
        System.out.println(
            "Code        : " + safe(department.getDepartmentCode())
        );
        System.out.println("Name        : " + safe(department.getName()));
        System.out.println(
            "Description : " + safe(department.getDescription())
        );
        System.out.println(
            "Active      : " + (department.isActive() ? "Yes" : "No")
        );
        System.out.println(
            "Created at  : " + safe(department.getCreatedAt())
        );
        System.out.println(
            "Updated at  : " + safe(department.getUpdatedAt())
        );
    }

    public static void printDepartmentTable(List<Department> departments) {
        if (departments == null || departments.isEmpty()) {
            System.out.println("No departments found.");
            return;
        }

        System.out.printf(
            "%-36s %-22s %-28s %-6s %-35s%n",
            "ID",
            "Code",
            "Name",
            "Active",
            "Description"
        );
        printDivider();

        for (Department department : departments) {
            System.out.printf(
                "%-36s %-22s %-28s %-6s %-35s%n",
                safe(department.getId()),
                safe(department.getDepartmentCode()),
                safe(department.getName()),
                department.isActive() ? "Yes" : "No",
                safe(department.getDescription())
            );
        }
    }

    private static String employeeName(Employee employee) {
        String firstName = employee.getFirstName() == null
            ? ""
            : employee.getFirstName();
        String lastName = employee.getLastName() == null
            ? ""
            : employee.getLastName();

        String name = (firstName + " " + lastName).trim();

        return name.isBlank()
            ? "-"
            : name;
    }

    private static String safe(Object value) {
        if (value == null) {
            return "-";
        }

        String text = value.toString();

        return text.isBlank()
            ? "-"
            : text;
    }
}
