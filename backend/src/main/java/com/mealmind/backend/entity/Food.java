package com.mealmind.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "foods")
public class Food {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String category;

    @Column(name = "serving_unit")
    private String servingUnit;

    @Column(name = "serving_quantity")
    private Double servingQuantity;

    private Double calories;
    private Double protein;
    private Double carbohydrates;
    private Double fat;

    private String source;

    public Food() {
    }

    // Getters and setters
    
}
