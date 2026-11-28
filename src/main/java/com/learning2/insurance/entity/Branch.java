package com.learning2.insurance.entity;

import com.learning2.insurance.enums.BranchLevel;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity 
public class Branch {
    @GeneratedValue 
    @Id 
    private int id;

    private String name;

    @ManyToOne 
    private Branch parent;

    @Enumerated(EnumType.STRING)
    private BranchLevel level;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Branch getParent() {
        return parent;
    }

    public void setParent(Branch parent) {
        this.parent = parent;
    }

    public BranchLevel getLevel() {
        return level;
    }

    public void setLevel(BranchLevel level) {
        this.level = level;
    }

    
}
