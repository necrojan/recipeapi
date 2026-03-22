package com.recipe.recipeapi.service.impl;

import com.recipe.recipeapi.dto.IngredientRequest;
import com.recipe.recipeapi.dto.RecipeRequest;
import com.recipe.recipeapi.dto.RecipeResponse;
import com.recipe.recipeapi.entity.Ingredient;
import com.recipe.recipeapi.entity.Recipe;
import com.recipe.recipeapi.exception.ResourceNotFoundException;
import com.recipe.recipeapi.repository.RecipeRepository;
import com.recipe.recipeapi.service.RecipeService;
import com.recipe.recipeapi.specification.RecipeSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;
    
    @Override
    public RecipeResponse createRecipe(RecipeRequest request) {
        Recipe recipe = mapToEntity(request);
        Recipe savedRecipe = recipeRepository.save(recipe);
        return mapToResponse(savedRecipe);
    }

    @Override
    public List<RecipeResponse> getAllRecipes() {
        return recipeRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public RecipeResponse getRecipeById(Long id) {
        Recipe recipe = findByRecipe(id);
        return mapToResponse(recipe);
    }

    @Override
    public RecipeResponse updateRecipe(Long id, RecipeRequest request) {
        Recipe recipe = findByRecipe(id);

        recipe.setTitle(request.getTitle());
        recipe.setDescription(request.getDescription());
        recipe.setServings(request.getServings());
        recipe.setVegetarian(request.getVegetarian());
        recipe.setInstructions(request.getInstructions());

        recipe.clearIngredients();
        for (IngredientRequest ingredient : request.getIngredients()) {
            recipe.addIngredient(
                    Ingredient.builder()
                            .name(ingredient.getName())
                            .quantity(ingredient.getQuantity())
                            .build()
            );
        }

        Recipe updatedRecipe = recipeRepository.save(recipe);
        return mapToResponse(updatedRecipe);
    }

    @Override
    public void deleteRecipe(Long id) {
        Recipe recipe = findByRecipe(id);
        recipeRepository.delete(recipe);
    }

    @Override
    public List<RecipeResponse> searchRecipes(
            Boolean vegetarian,
            Integer servings,
            List<String> includeIngredients,
            List<String> excludeIngredients,
            String instruction
    ) {
        return recipeRepository.findAll(
                        RecipeSpecification.filterRecipes(
                                vegetarian,
                                servings,
                                includeIngredients,
                                excludeIngredients,
                                instruction
                        )
                ).stream()
                .map(this::mapToResponse)
                .toList();
    }

    private Recipe mapToEntity(RecipeRequest recipeRequest) {
        Recipe recipe = Recipe.builder()
                .title(recipeRequest.getTitle())
                .description(recipeRequest.getDescription())
                .servings(recipeRequest.getServings())
                .vegetarian(recipeRequest.getVegetarian())
                .instructions(recipeRequest.getInstructions())
                .build();

        for (IngredientRequest ingredientRequest : recipeRequest.getIngredients()) {
            recipe.addIngredient(
                    Ingredient.builder()
                            .name(ingredientRequest.getName())
                            .quantity(ingredientRequest.getQuantity())
                            .build()
            );
        }

        return recipe;
    }

    private RecipeResponse mapToResponse(Recipe recipe) {
        List<IngredientRequest> ingredients = recipe.getIngredients()
                .stream()
                .map(i -> IngredientRequest.builder()
                        .name(i.getName())
                        .quantity(i.getQuantity())
                        .build())
                .toList();

        return RecipeResponse.builder()
                .id(recipe.getId())
                .title(recipe.getTitle())
                .description(recipe.getDescription())
                .servings(recipe.getServings())
                .vegetarian(recipe.getVegetarian())
                .ingredients(ingredients)
                .instructions(recipe.getInstructions())
                .build();
    }

    private Recipe findByRecipe(Long id) {
        return recipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recipe not found with id: " + id));
    }
}
