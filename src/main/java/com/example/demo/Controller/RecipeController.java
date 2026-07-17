package com.example.demo.Controller;

import com.example.demo.dto.PaginatedResponse;
import com.example.demo.model.Recipe;
import com.example.demo.Service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    @PostMapping
    public ResponseEntity<Recipe> saveRecipe(@RequestBody Recipe recipe) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recipeService.saveRecipe(recipe));
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        int count = recipeService.loadFromUpload(file);
        return ResponseEntity.ok(count + " recipes loaded from uploaded file");
    }

    @GetMapping
    public ResponseEntity<PaginatedResponse<Recipe>> getRecipes(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        Page<Recipe> result = recipeService.getPaginatedSortedByRating(page, limit);
        PaginatedResponse<Recipe> response = new PaginatedResponse<>(
                page, limit, result.getTotalElements(), result.getContent());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<java.util.Map<String, Object>> searchRecipes(
            @RequestParam(required = false) String calories,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) String total_time,
            @RequestParam(required = false) String rating) {

        java.util.List<Recipe> results = recipeService.searchRecipes(calories, title, cuisine, total_time, rating);
        java.util.Map<String, Object> response = new java.util.LinkedHashMap<>();
        response.put("data", results);
        return ResponseEntity.ok(response);
    }
}
