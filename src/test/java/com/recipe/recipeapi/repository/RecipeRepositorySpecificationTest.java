package com.recipe.recipeapi.repository;

import com.recipe.recipeapi.entity.Ingredient;
import com.recipe.recipeapi.entity.Recipe;
import com.recipe.recipeapi.specification.RecipeSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class RecipeRepositorySpecificationTest {

    @Autowired
    private RecipeRepository recipeRepository;

    @Test
    @DisplayName("Should filter by vegetarian")
    void shouldFilterByVegetarian() {
        Recipe veg = buildRecipe("Vegetable Stir Fry", true, 3,
                List.of("Broccoli", "Garlic"),
                List.of("Stir fry vegetables"));

        Recipe meat = buildRecipe("Meat Stir Fry", false, 3,
                List.of("Meat", "Garlic"),
                List.of("Cook meat"));

        recipeRepository.saveAll(List.of(veg, meat));

        List<Recipe> results = recipeRepository.findAll(
                RecipeSpecification.filterRecipes(true, null, null, null, null)
        );

        assertEquals(1, results.size());
        assertEquals("Vegetable Stir Fry", results.get(0).getTitle());
    }

    @Test
    @DisplayName("Should filter by servings")
    void shouldFilterByServings() {
        Recipe recipe1 = buildRecipe("Recipe One", true, 2,
                List.of("Broccoli"), List.of("Cook"));
        Recipe recipe2 = buildRecipe("Recipe Two", false, 4,
                List.of("Meat"), List.of("Cook"));

        recipeRepository.saveAll(List.of(recipe1, recipe2));

        List<Recipe> results = recipeRepository.findAll(
                RecipeSpecification.filterRecipes(null, 4, null, null, null)
        );

        assertEquals(1, results.size());
        assertEquals("Recipe Two", results.get(0).getTitle());
    }

    @Test
    @DisplayName("Should filter by included ingredient")
    void shouldFilterByIncludedIngredient() {
        Recipe veg = buildRecipe("Vegetable Stir Fry", true, 3,
                List.of("Broccoli", "Garlic"),
                List.of("Stir fry vegetables"));

        Recipe meat = buildRecipe("Meat Stir Fry", false, 3,
                List.of("Meat", "Garlic"),
                List.of("Cook meat"));

        recipeRepository.saveAll(List.of(veg, meat));

        List<Recipe> results = recipeRepository.findAll(
                RecipeSpecification.filterRecipes(null, null, List.of("broccoli"), null, null)
        );

        assertEquals(1, results.size());
        assertEquals("Vegetable Stir Fry", results.get(0).getTitle());
    }

    @Test
    @DisplayName("Should filter by excluded ingredient")
    void shouldFilterByExcludedIngredient() {
        Recipe veg = buildRecipe("Vegetable Stir Fry", true, 3,
                List.of("Broccoli", "Garlic"),
                List.of("Stir fry vegetables"));

        Recipe meat = buildRecipe("Meat Stir Fry", false, 3,
                List.of("Meat", "Garlic"),
                List.of("Cook meat"));

        recipeRepository.saveAll(List.of(veg, meat));

        List<Recipe> results = recipeRepository.findAll(
                RecipeSpecification.filterRecipes(null, null, null, List.of("broccoli"), null)
        );

        assertEquals(1, results.size());
        assertEquals("Meat Stir Fry", results.get(0).getTitle());
    }

    @Test
    @DisplayName("Should filter by instruction content")
    void shouldFilterByInstructionContent() {
        Recipe veg = buildRecipe("Vegetable Stir Fry", true, 3,
                List.of("Broccoli", "Garlic"),
                List.of("Chop vegetables", "Stir fry garlic"));

        Recipe meat = buildRecipe("Meat Stir Fry", false, 3,
                List.of("Meat", "Garlic"),
                List.of("Boil meat"));

        recipeRepository.saveAll(List.of(veg, meat));

        List<Recipe> results = recipeRepository.findAll(
                RecipeSpecification.filterRecipes(null, null, null, null, "stir")
        );

        assertEquals(1, results.size());
        assertEquals("Vegetable Stir Fry", results.get(0).getTitle());
    }

    @Test
    @DisplayName("Should combine multiple filters")
    void shouldCombineMultipleFilters() {
        Recipe veg = buildRecipe("Vegetable Stir Fry", true, 3,
                List.of("Broccoli", "Garlic"),
                List.of("Chop vegetables", "Stir fry garlic"));

        Recipe meat = buildRecipe("Meat Stir Fry", false, 3,
                List.of("Meat", "Garlic"),
                List.of("Cook meat"));

        recipeRepository.saveAll(List.of(veg, meat));

        List<Recipe> results = recipeRepository.findAll(
                RecipeSpecification.filterRecipes(
                        true,
                        3,
                        List.of("broccoli"),
                        List.of("meat"),
                        "stir"
                )
        );

        assertEquals(1, results.size());
        assertEquals("Vegetable Stir Fry", results.get(0).getTitle());
    }

    private Recipe buildRecipe(
            String title,
            Boolean vegetarian,
            Integer servings,
            List<String> ingredientNames,
            List<String> instructions
    ) {
        Recipe recipe = Recipe.builder()
                .title(title)
                .description(title + " description")
                .servings(servings)
                .vegetarian(vegetarian)
                .instructions(instructions)
                .build();

        for (String ingredientName : ingredientNames) {
            recipe.addIngredient(
                    Ingredient.builder()
                            .name(ingredientName)
                            .quantity("1")
                            .build()
            );
        }

        return recipe;
    }
}