package com.recipe.recipeapi.specification;

import com.recipe.recipeapi.entity.Ingredient;
import com.recipe.recipeapi.entity.Recipe;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class RecipeSpecification {

    public static Specification<Recipe> filterRecipes(
            Boolean vegetarian,
            Integer servings,
            List<String> includeIngredients,
            List<String> excludeIngredients,
            String instruction
    ) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);

            List<Predicate> predicates = new ArrayList<>();

            if (vegetarian != null) {
                predicates.add(criteriaBuilder.equal(root.get("vegetarian"), vegetarian));
            }

            if (servings != null) {
                predicates.add(criteriaBuilder.equal(root.get("servings"), servings));
            }

            if (instruction != null && !instruction.isBlank()) {
                Join<Object, Object> instructionJoin = root.join("instructions");
                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(instructionJoin.as(String.class)),
                                "%" + instruction.toLowerCase() + "%"
                        )
                );
            }

            if (includeIngredients != null && !includeIngredients.isEmpty()) {
                for (String ingredient : includeIngredients) {
                    Join<Recipe, Ingredient> ingredientJoin = root.join("ingredients");
                    predicates.add(
                            criteriaBuilder.like(
                                    criteriaBuilder.lower(ingredientJoin.get("name")),
                                    "%" + ingredient.toLowerCase() + "%"
                            )
                    );
                }
            }

            if (excludeIngredients != null && !excludeIngredients.isEmpty()) {
                for (String ingredient : excludeIngredients) {
                    Subquery<Long> subquery = query.subquery(Long.class);
                    var subRoot = subquery.from(Recipe.class);
                    Join<Recipe, Ingredient> subIngredientJoin = subRoot.join("ingredients");

                    subquery.select(subRoot.get("id"))
                            .where(
                                    criteriaBuilder.equal(subRoot.get("id"), root.get("id")),
                                    criteriaBuilder.like(
                                            criteriaBuilder.lower(subIngredientJoin.get("name")),
                                            "%" + ingredient.toLowerCase() + "%"
                                    )
                            );

                    predicates.add(criteriaBuilder.not(criteriaBuilder.exists(subquery)));
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}