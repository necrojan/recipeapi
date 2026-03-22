package com.recipe.recipeapi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recipes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private Integer servings;

    @Column(nullable = false)
    private Boolean vegetarian;

    @OneToMany(
            mappedBy = "recipe",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<Ingredient> ingredients = new ArrayList<>();

    // collection of simple values not a separate entity
    @ElementCollection
    @CollectionTable(
            name = "recipe_instructions",
            joinColumns = @JoinColumn(name = "recipe_id")
    )
    @Column(name = "instruction", length = 2000)
    @Builder.Default
    private List<String> instructions = new ArrayList<>();

    public void addIngredient(Ingredient ingredient) {
        ingredients.add(ingredient);
        // set this ingredient to this recipe.
        ingredient.setRecipe(this);
    }

    public void clearIngredients() {
        for (Ingredient ingredient : ingredients) {
            ingredient.setRecipe(null);
        }
        ingredients.clear();
    }
}