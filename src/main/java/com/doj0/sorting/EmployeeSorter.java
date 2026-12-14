package com.doj0.sorting;

import java.util.Comparator;

import com.doj0.domain.model.Employee;

public class EmployeeSorter {

    public static final Comparator<Employee> BY_NAME 
        = Comparator.comparing(Employee::getFirstName);

    public static final Comparator<Employee> BY_DATE_HIRED
        = Comparator.comparing(Employee::getDateHired);

    public static final Comparator<Employee> BY_CREATED_AT
        = Comparator.comparing(Employee::getCreatedAt);
}
