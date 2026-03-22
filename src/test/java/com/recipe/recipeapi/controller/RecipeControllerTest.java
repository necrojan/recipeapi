package com.recipe.recipeapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recipe.recipeapi.dto.IngredientRequest;
import com.recipe.recipeapi.dto.RecipeRequest;
import com.recipe.recipeapi.dto.RecipeResponse;
import com.recipe.recipeapi.exception.ResourceNotFoundException;
import com.recipe.recipeapi.service.RecipeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeController.class)
class RecipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RecipeService recipeService;

    @Test
    @DisplayName("Should create recipe")
    void shouldCreateRecipe() throws Exception {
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

        RecipeResponse response = RecipeResponse.builder()
                .id(1L)
                .title("Vegetable Stir Fry")
                .description("Healthy mixed vegetables")
                .servings(3)
                .vegetarian(true)
                .ingredients(request.getIngredients())
                .instructions(request.getInstructions())
                .build();

        when(recipeService.createRecipe(any(RecipeRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Vegetable Stir Fry"))
                .andExpect(jsonPath("$.vegetarian").value(true));
    }

    @Test
    @DisplayName("Should get all recipes")
    void shouldGetAllRecipes() throws Exception {
        List<RecipeResponse> responses = List.of(
                RecipeResponse.builder()
                        .id(1L)
                        .title("Vegetable Stir Fry")
                        .description("Healthy mixed vegetables")
                        .servings(3)
                        .vegetarian(true)
                        .ingredients(List.of())
                        .instructions(List.of("Cook"))
                        .build()
        );

        when(recipeService.getAllRecipes()).thenReturn(responses);

        mockMvc.perform(get("/api/recipes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Vegetable Stir Fry"));
    }

    @Test
    @DisplayName("Should get recipe by id")
    void shouldGetRecipeById() throws Exception {
        RecipeResponse response = RecipeResponse.builder()
                .id(1L)
                .title("Vegetable Stir Fry")
                .description("Healthy mixed vegetables")
                .servings(3)
                .vegetarian(true)
                .ingredients(List.of())
                .instructions(List.of("Cook"))
                .build();

        when(recipeService.getRecipeById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/recipes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Vegetable Stir Fry"));
    }

    @Test
    @DisplayName("Should return 404 when recipe not found")
    void shouldReturnNotFoundWhenRecipeDoesNotExist() throws Exception {
        when(recipeService.getRecipeById(99L))
                .thenThrow(new ResourceNotFoundException("Recipe not found with id: 99"));

        mockMvc.perform(get("/api/recipes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should update recipe")
    void shouldUpdateRecipe() throws Exception {
        RecipeRequest request = RecipeRequest.builder()
                .title("Vegetable Stir Fry Updated")
                .description("Updated description")
                .servings(4)
                .vegetarian(true)
                .ingredients(List.of(
                        IngredientRequest.builder().name("Broccoli").quantity("2 cups").build()
                ))
                .instructions(List.of("Updated step"))
                .build();

        RecipeResponse response = RecipeResponse.builder()
                .id(1L)
                .title("Vegetable Stir Fry Updated")
                .description("Updated description")
                .servings(4)
                .vegetarian(true)
                .ingredients(request.getIngredients())
                .instructions(request.getInstructions())
                .build();

        when(recipeService.updateRecipe(eq(1L), any(RecipeRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/recipes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Vegetable Stir Fry Updated"))
                .andExpect(jsonPath("$.servings").value(4));
    }

    @Test
    @DisplayName("Should delete recipe")
    void shouldDeleteRecipe() throws Exception {
        doNothing().when(recipeService).deleteRecipe(1L);

        mockMvc.perform(delete("/api/recipes/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should search recipes with filters")
    void shouldSearchRecipes() throws Exception {
        List<RecipeResponse> responses = List.of(
                RecipeResponse.builder()
                        .id(1L)
                        .title("Vegetable Stir Fry")
                        .description("Healthy mixed vegetables")
                        .servings(3)
                        .vegetarian(true)
                        .ingredients(List.of(
                                IngredientRequest.builder().name("Broccoli").quantity("1 cup").build()
                        ))
                        .instructions(List.of("Stir fry the garlic."))
                        .build()
        );

        when(recipeService.searchRecipes(
                true,
                3,
                List.of("broccoli"),
                List.of("meat"),
                "stir"
        )).thenReturn(responses);

        mockMvc.perform(get("/api/recipes/search")
                        .param("vegetarian", "true")
                        .param("servings", "3")
                        .param("includeIngredients", "broccoli")
                        .param("excludeIngredients", "meat")
                        .param("instruction", "stir"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Vegetable Stir Fry"));
    }
}