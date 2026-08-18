package com.mealmind.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "recipe_ingredients")
@Getter
public class RecipeIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @ManyToOne
    @JoinColumn(name = "food_id", nullable = false)
    private Food food;

    @Column(nullable = false)
    private Double quantity;

    private String unit;

    protected RecipeIngredient() {
    }

    public RecipeIngredient(Recipe recipe, Food food, Double quantity, String unit) {
        this.recipe = recipe;
        this.food = food;
        this.quantity = quantity;
        this.unit = unit;
    }
}
