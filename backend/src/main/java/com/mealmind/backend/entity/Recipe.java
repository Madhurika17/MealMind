package com.mealmind.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "recipes")
@Getter
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Double servings;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    private String source;

    protected Recipe() {
    }

    public Recipe(String name, String description, Double servings, String instructions, String source) {
        update(name, description, servings, instructions, source);
    }

    public void update(String name, String description, Double servings, String instructions, String source) {
        this.name = name;
        this.description = description;
        this.servings = servings;
        this.instructions = instructions;
        this.source = source;
    }
}
