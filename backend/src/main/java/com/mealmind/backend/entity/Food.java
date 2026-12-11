package com.mealmind.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "foods")
@Getter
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

    /** Grams of dietary fibre per serving; null when not available. */
    private Double fibre;

    protected Food() {
    }

    public Food(
            String name,
            String category,
            String servingUnit,
            Double servingQuantity,
            Double calories,
            Double protein,
            Double carbohydrates,
            Double fat,
            String source) {
        update(name, category, servingUnit, servingQuantity, calories, protein, carbohydrates, fat, source);
    }

    public void update(
            String name,
            String category,
            String servingUnit,
            Double servingQuantity,
            Double calories,
            Double protein,
            Double carbohydrates,
            Double fat,
            String source) {
        this.name = name;
        this.category = category;
        this.servingUnit = servingUnit;
        this.servingQuantity = servingQuantity;
        this.calories = calories;
        this.protein = protein;
        this.carbohydrates = carbohydrates;
        this.fat = fat;
        this.source = source;
    }

    public void setFibre(Double fibre) {
        this.fibre = fibre;
    }
}
