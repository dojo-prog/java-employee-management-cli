package com.doj0.specification;

import java.util.UUID;
import java.util.function.Predicate;

import com.doj0.domain.model.Department;

public class DepartmentSpecification {

    public Predicate<Department> containsKeyword(
        String search
    ) {
        return d -> 
            d.getName().toLowerCase()
                .contains(search.toLowerCase());
    }

    public Predicate<Department> isActive() {
        return d -> d.isActive(); 
    }

    public Predicate<Department> matchesId(UUID id) {
        return d -> d.getId().equals(id); 
    }
    
    public Predicate<Department> matchesName(String name) {
        return d -> d.getName().equalsIgnoreCase(name); 
    }

    public Predicate<Department> matchesCode(String code) {
        return d -> d.getDepartmentCode().equalsIgnoreCase(code); 
    }
}
