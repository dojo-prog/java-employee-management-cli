package com.doj0.specification;

import java.time.LocalDate;
import java.util.UUID;
import java.util.function.Predicate;

import com.doj0.domain.enums.EmploymentStatus;
import com.doj0.domain.enums.EmploymentType;
import com.doj0.domain.model.Employee;

public class EmployeeSpecification {

    public Predicate<Employee> containsKeyword(String search) {
        return e -> 
            e.getFirstName().toLowerCase()
                .contains(search.toLowerCase()) || 
            e.getLastName().toLowerCase()
                .contains(search.toLowerCase()) ||
            e.getEmail().toLowerCase()
                .contains(search.toLowerCase());
    }

    public Predicate<Employee> belongsToEmploymentType(
        EmploymentType employmentType
    ) {
        return e -> e.getEmploymentType() == employmentType;
    }

    public Predicate<Employee> belongsToEmploymentStatus(
        EmploymentStatus employmentStatus
    ) {
        return e -> e.getEmploymentStatus() == employmentStatus;
    }

    public Predicate<Employee> belongsToDepartment(
        UUID departmentId
    ) {
        return e -> e.getDepartmentId().equals(departmentId);
    }

    public Predicate<Employee> meetsMinHireDate(
        LocalDate hireDate
    ) {
        return e -> !e.getDateHired().isBefore(hireDate);
    }

    public Predicate<Employee> meetsMaxHireDate(
        LocalDate hireDate
    ) {
        return e -> !e.getDateHired().isAfter(hireDate);
    }

    public Predicate<Employee> matchesName(String fname, String lname) {
        return e -> 
            e.getFirstName().equalsIgnoreCase(fname) &&
            e.getLastName().equalsIgnoreCase(lname);
    }

    public Predicate<Employee> matchesId(UUID id) {
        return e -> e.getId().equals(id);
    }

    public Predicate<Employee> matchesEmpNumber(String empNumber) {
        return e -> e.getEmployeeNumber().equalsIgnoreCase(empNumber);
    }

    public Predicate<Employee> matchesEmail(String email) {
        return e -> e.getEmail().equalsIgnoreCase(email);
    }
}
