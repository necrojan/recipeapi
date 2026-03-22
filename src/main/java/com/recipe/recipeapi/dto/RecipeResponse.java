package com.recipe.recipeapi.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipeResponse {
    private Long id;
    private String title;
    private String description;
    private Integer servings;
    private Boolean vegetarian;
    private List<IngredientRequest> ingredients;
    private List<String> instructions;
}