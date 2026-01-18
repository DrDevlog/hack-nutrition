package com.hacknutrition.repository;

import com.hacknutrition.entity.SavedRecipe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedRecipeRepository extends JpaRepository<SavedRecipe, Long> {
    boolean existsByRecipeId(Long recipeId);
}