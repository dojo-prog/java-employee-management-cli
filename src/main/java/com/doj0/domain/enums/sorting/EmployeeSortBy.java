package com.doj0.domain.enums.sorting;

import java.util.Comparator;

import com.doj0.domain.model.Employee;
import com.doj0.sorting.EmployeeSorter;

public enum EmployeeSortBy {
    
    NAME(EmployeeSorter.BY_NAME),
    DATE_HIRED(EmployeeSorter.BY_DATE_HIRED),
    CREATED_AT(EmployeeSorter.BY_CREATED_AT);

    private Comparator<Employee> sorter;

    EmployeeSortBy(
        Comparator<Employee> sorter
    ) {
        this.sorter = sorter;
    }

    public Comparator<Employee> getSorter() {
        return sorter;
    }
}
