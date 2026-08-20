package com.mealmind.backend.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "meal_items")
@Getter
@Setter
public class MealItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "meal_id", nullable = false)
    private Meal meal;

    @ManyToOne
    @JoinColumn(name = "food_id")
    private Food food;

    @ManyToOne
    @JoinColumn(name = "recipe_id")
    private Recipe recipe;

    private String description;
    private Double quantity;
    private String unit;

    @Column(name = "estimated_grams")
    private Double estimatedGrams;

    private Double calories;
    private Double protein;
    private Double carbohydrates;
    private Double fat;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    public MealItem() {
    }    
}
