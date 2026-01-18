package com.hacknutrition.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class RecipeService {
    
    @Value("${spoonacular.api.key}")
    private String apiKey;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    public Map<String, Object> searchRecipes(String query) {
        String url = "https://api.spoonacular.com/recipes/complexSearch?query=" + query + 
                     "&number=12&addRecipeNutrition=true&apiKey=" + apiKey;
        System.out.println("API URL: " + url); // Debug line
        return restTemplate.getForObject(url, Map.class);
    }
    
    public Map<String, Object> getRecipeDetails(Long id) {
        String url = "https://api.spoonacular.com/recipes/" + id + "/information?includeNutrition=true&apiKey=" + apiKey;
        return restTemplate.getForObject(url, Map.class);
    }
}