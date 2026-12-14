package com.doj0.sorting;

import java.util.Comparator;

import com.doj0.domain.model.Department;

public class DepartmentSorter {

    public final Comparator<Department> BY_NAME 
        = Comparator.comparing(Department::getName);

    public final Comparator<Department> BY_CREATED_AT 
        = Comparator.comparing(Department::getCreatedAt);
}
