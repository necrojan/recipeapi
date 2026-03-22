package com.recipe.recipeapi.service;

import com.recipe.recipeapi.dto.IngredientRequest;
import com.recipe.recipeapi.dto.RecipeRequest;
import com.recipe.recipeapi.dto.RecipeResponse;
import com.recipe.recipeapi.entity.Recipe;
import com.recipe.recipeapi.exception.ResourceNotFoundException;
import com.recipe.recipeapi.repository.RecipeRepository;
import com.recipe.recipeapi.service.impl.RecipeServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;


import java.util.List;
import java.util.Optional;

import static com.recipe.recipeapi.specification.RecipeSpecification.filterRecipes;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class RecipeServiceImplTest {

    @Mock
    private RecipeRepository recipeRepository;

    @InjectMocks
    private RecipeServiceImpl recipeService;

    @Test
    @DisplayName("Should create recipe")
    void shouldCreateRecipe() {
        RecipeRequest request = RecipeRequest.builder()
                .title("Vegetable Stir Fry")
                .description("Healthy mixed vegetables")
                .servings(3)
                .vegetarian(true)
                .ingredients(List.of(
                        IngredientRequest.builder().name("Broccoli").quantity("1 cup").build(),
                        IngredientRequest.builder().name("Garlic").quantity("3 cloves").build()
                ))
                .instructions(List.of(
                        "Chop the vegetables.",
                        "Stir fry the garlic.",
                        "Add vegetables and cook."
                ))
                .build();

        Recipe savedRecipe = Recipe.builder()
                .id(1L)
                .title("Vegetable Stir Fry")
                .description("Healthy mixed vegetables")
                .servings(3)
                .vegetarian(true)
                .instructions(request.getInstructions())
                .build();

        when(recipeRepository.save(any(Recipe.class))).thenReturn(savedRecipe);

        RecipeResponse response = recipeService.createRecipe(request);

        assertNotNull(response);
        assertEquals("Vegetable Stir Fry", response.getTitle());
        assertEquals(3, response.getServings());
        assertEquals(true, response.getVegetarian());
        verify(recipeRepository, times(1)).save(any(Recipe.class));
    }

    @Test
    @DisplayName("Should get all recipes")
    void shouldGetAllRecipes() {
        Recipe recipe1 = Recipe.builder()
                .id(1L)
                .title("Vegetable Stir Fry")
                .description("Healthy mixed vegetables")
                .servings(3)
                .vegetarian(true)
                .instructions(List.of("Cook"))
                .build();

        Recipe recipe2 = Recipe.builder()
                .id(2L)
                .title("Meat Stir Fry")
                .description("Meat stir fry with vegetables")
                .servings(3)
                .vegetarian(false)
                .instructions(List.of("Cook"))
                .build();

        when(recipeRepository.findAll()).thenReturn(List.of(recipe1, recipe2));

        List<RecipeResponse> responses = recipeService.getAllRecipes();

        assertEquals(2, responses.size());
        assertEquals("Vegetable Stir Fry", responses.get(0).getTitle());
        assertEquals("Meat Stir Fry", responses.get(1).getTitle());
    }

    @Test
    @DisplayName("Should get recipe by id")
    void shouldGetRecipeById() {
        Recipe recipe = Recipe.builder()
                .id(1L)
                .title("Vegetable Stir Fry")
                .description("Healthy mixed vegetables")
                .servings(3)
                .vegetarian(true)
                .instructions(List.of("Cook"))
                .build();

        when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));

        RecipeResponse response = recipeService.getRecipeById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Vegetable Stir Fry", response.getTitle());
    }

    @Test
    @DisplayName("Should throw exception when recipe not found")
    void shouldThrowExceptionWhenRecipeNotFound() {
        when(recipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> recipeService.getRecipeById(99L));
    }

    @Test
    @DisplayName("Should update recipe")
    void shouldUpdateRecipe() {
        Recipe existingRecipe = Recipe.builder()
                .id(1L)
                .title("Old Title")
                .description("Old Description")
                .servings(2)
                .vegetarian(false)
                .instructions(List.of("Old step"))
                .build();

        RecipeRequest request = RecipeRequest.builder()
                .title("Updated Title")
                .description("Updated Description")
                .servings(4)
                .vegetarian(true)
                .ingredients(List.of(
                        IngredientRequest.builder().name("Broccoli").quantity("1 cup").build()
                ))
                .instructions(List.of("Updated step"))
                .build();

        Recipe updatedRecipe = Recipe.builder()
                .id(1L)
                .title("Updated Title")
                .description("Updated Description")
                .servings(4)
                .vegetarian(true)
                .instructions(List.of("Updated step"))
                .build();

        when(recipeRepository.findById(1L)).thenReturn(Optional.of(existingRecipe));
        when(recipeRepository.save(any(Recipe.class))).thenReturn(updatedRecipe);

        RecipeResponse response = recipeService.updateRecipe(1L, request);

        assertEquals("Updated Title", response.getTitle());
        assertEquals(4, response.getServings());
        assertEquals(true, response.getVegetarian());
    }

    @Test
    @DisplayName("Should delete recipe")
    void shouldDeleteRecipe() {
        Recipe recipe = Recipe.builder()
                .id(1L)
                .title("Recipe")
                .build();

        when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));

        recipeService.deleteRecipe(1L);

        verify(recipeRepository, times(1)).delete(recipe);
    }

    @Test
    @DisplayName("Should search recipes using specification")
    void shouldSearchRecipes() {
        Recipe recipe = Recipe.builder()
                .id(1L)
                .title("Vegetable Stir Fry")
                .description("Healthy mixed vegetables")
                .servings(3)
                .vegetarian(true)
                .instructions(List.of("Stir fry garlic"))
                .build();

        @SuppressWarnings("unchecked")
        Specification<Recipe> specification = mock(Specification.class);

        try (MockedStatic<com.recipe.recipeapi.specification.RecipeSpecification> mockedStatic =
                     mockStatic(com.recipe.recipeapi.specification.RecipeSpecification.class)) {

            mockedStatic.when(() -> filterRecipes(
                    true,
                    3,
                    List.of("broccoli"),
                    List.of("meat"),
                    "stir"
            )).thenReturn(specification);

            when(recipeRepository.findAll(specification)).thenReturn(List.of(recipe));

            List<RecipeResponse> responses = recipeService.searchRecipes(
                    true,
                    3,
                    List.of("broccoli"),
                    List.of("meat"),
                    "stir"
            );

            assertEquals(1, responses.size());
            assertEquals("Vegetable Stir Fry", responses.get(0).getTitle());
        }
    }
}