package com.doj0.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Department {

    private UUID id; 
    
    private String departmentCode; 
    private String name; 
    private String description; 
    
    private boolean active; 
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
