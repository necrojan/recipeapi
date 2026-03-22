package com.recipe.recipeapi.service;

import com.recipe.recipeapi.dto.RecipeRequest;
import com.recipe.recipeapi.dto.RecipeResponse;

import java.util.List;

public interface RecipeService {
    RecipeResponse createRecipe(RecipeRequest request);
    List<RecipeResponse> getAllRecipes();
    RecipeResponse getRecipeById(Long id);
    RecipeResponse updateRecipe(Long id, RecipeRequest request);
    void deleteRecipe(Long id);
    List<RecipeResponse> searchRecipes(
            Boolean vegetarian,
            Integer servings,
            List<String> includeIngredients,
            List<String> excludeIngredients,
            String instructions
    );
}
