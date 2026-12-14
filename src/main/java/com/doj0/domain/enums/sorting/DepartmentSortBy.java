package com.doj0.domain.enums.sorting;

import java.util.Comparator;

import com.doj0.domain.model.Department;
import com.doj0.sorting.DepartmentSorter;

public enum DepartmentSortBy {

    NAME(DepartmentSorter.BY_NAME), 
    CREATED_AT(DepartmentSorter.BY_CREATED_AT);

    private Comparator<Department> sorter;
    
    DepartmentSortBy(
        Comparator<Department> sorter
    ) {
        this.sorter = sorter;
    }

    public Comparator<Department> getSorter() {
        return sorter;
    }
}
