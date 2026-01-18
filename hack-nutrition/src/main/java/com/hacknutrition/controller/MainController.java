package com.hacknutrition.controller;

import com.hacknutrition.dto.DailyTotals;
import com.hacknutrition.entity.MealLog;

import com.hacknutrition.entity.SavedRecipe;
import com.hacknutrition.repository.MealLogRepository;
import com.hacknutrition.repository.SavedRecipeRepository;
import com.hacknutrition.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
public class MainController {
    
    @Autowired
    private MealLogRepository mealLogRepository;
    
    @Autowired
    private SavedRecipeRepository savedRecipeRepository;
    
    @Autowired
    private RecipeService recipeService;
    
    @GetMapping("/")
    public String home() {
        return "index";
    }
    
    @GetMapping("/meals")
    public String meals(
            @RequestParam(required = false) String date,
            Model model
    ) {
        LocalDate selectedDate =
                (date == null) ? LocalDate.now() : LocalDate.parse(date);

        List<MealLog> entries = mealLogRepository.findByDate(selectedDate);

        DailyTotals totals = new DailyTotals();
        for (MealLog e : entries) {
            totals.calories += e.getCalories();
            totals.protein += e.getProtein();
            totals.carbs += e.getCarbs();
            totals.fat += e.getFat();
        }

        model.addAttribute("entries", entries);
        model.addAttribute("totals", totals);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("previousDate", selectedDate.minusDays(1));
        model.addAttribute("nextDate", selectedDate.plusDays(1));

        return "meals";
    }
    
    @PostMapping("/meals/add")
    public String addMeal(
            @RequestParam String date,
            @RequestParam String name,
            @RequestParam int calories,
            @RequestParam int protein,
            @RequestParam int carbs,
            @RequestParam int fat
    ) {
        MealLog entry = new MealLog();
        entry.setDate(LocalDate.parse(date));
        entry.setName(name);
        entry.setCalories(calories);
        entry.setProtein(protein);
        entry.setCarbs(carbs);
        entry.setFat(fat);

        mealLogRepository.save(entry);

        return "redirect:/meals?date=" + date;
    }
    
    @PostMapping("/meals/delete/{id}")
    public String deleteMeal(@PathVariable Long id) {
        mealLogRepository.deleteById(id);
        return "redirect:/meals";
    }
    
    @GetMapping("/recipes")
    public String recipes(@RequestParam(required = false) String query, Model model) {
        if (query != null && !query.isEmpty()) {
            Map<String, Object> results = recipeService.searchRecipes(query);
            model.addAttribute("results", results.get("results"));
        }
        model.addAttribute("query", query);
        return "recipes";
    }
    
    @GetMapping("/recipe/{id}")
    public String recipeDetail(@PathVariable Long id, Model model) {
        Map<String, Object> recipe = recipeService.getRecipeDetails(id);
        model.addAttribute("recipe", recipe);
        model.addAttribute("isSaved", savedRecipeRepository.existsByRecipeId(id));
        return "recipe-detail";
    }
    
    @PostMapping("/cookbook/save")
    public String saveRecipe(@RequestParam Long recipeId) {
        Map<String, Object> recipe = recipeService.getRecipeDetails(recipeId);
        
        SavedRecipe saved = new SavedRecipe();
        saved.setRecipeId(recipeId);
        saved.setTitle((String) recipe.get("title"));
        saved.setImageUrl((String) recipe.get("image"));
        
        Integer calories = 0;
        if (recipe.get("nutrition") != null) {
            Map<String, Object> nutrition = (Map<String, Object>) recipe.get("nutrition");
            if (nutrition.get("nutrients") != null) {
                java.util.List<Map<String, Object>> nutrients = 
                    (java.util.List<Map<String, Object>>) nutrition.get("nutrients");
                if (!nutrients.isEmpty()) {
                    Object amountObj = nutrients.get(0).get("amount");
                    if (amountObj != null) {
                        calories = ((Number) amountObj).intValue();
                    }
                }
            }
        }
        saved.setCalories(calories);
        
        savedRecipeRepository.save(saved);
        return "redirect:/recipe/" + recipeId;
    }
    
    @GetMapping("/cookbook")
    public String cookbook(Model model) {
        model.addAttribute("recipes", savedRecipeRepository.findAll());
        return "cookbook";
    }
    
    @PostMapping("/cookbook/delete/{id}")
    public String deleteSavedRecipe(@PathVariable Long id) {
        savedRecipeRepository.deleteById(id);
        return "redirect:/cookbook";
    }
}