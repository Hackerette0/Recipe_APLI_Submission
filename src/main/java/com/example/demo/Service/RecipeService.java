package com.example.demo.Service;

import com.example.demo.model.Recipe;
import com.example.demo.Repository.RecipeRepository;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class RecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .enable(JsonReadFeature.ALLOW_NON_NUMERIC_NUMBERS)
            .build();

    public Recipe saveRecipe(Recipe recipe) {
        return recipeRepository.save(recipe);
    }

    public int loadFromUpload(MultipartFile file) throws IOException {
        com.fasterxml.jackson.databind.JsonNode root = objectMapper.readTree(file.getInputStream());

        com.fasterxml.jackson.databind.JsonNode arrayNode;
        if (root.isArray()) {
            arrayNode = root;
        } else if (root.isObject()) {
            arrayNode = null;
            java.util.Iterator<Map.Entry<String, com.fasterxml.jackson.databind.JsonNode>> fields = root.fields();
            while (fields.hasNext()) {
                Map.Entry<String, com.fasterxml.jackson.databind.JsonNode> entry = fields.next();
                if (entry.getValue().isArray()) {
                    arrayNode = entry.getValue();
                    break;
                }
            }
            if (arrayNode == null) {
                arrayNode = objectMapper.createArrayNode();
                for (com.fasterxml.jackson.databind.JsonNode v : root) {
                    ((com.fasterxml.jackson.databind.node.ArrayNode) arrayNode).add(v);
                }
            }
        } else {
            throw new IOException("Unrecognized JSON root shape");
        }

        Recipe[] recipes = objectMapper.treeToValue(arrayNode, Recipe[].class);
        recipeRepository.saveAll(List.of(recipes));
        return recipes.length;
    }

    public Page<Recipe> getPaginatedSortedByRating(int page, int limit) {
        int zeroIndexedPage = Math.max(page - 1, 0);
        Pageable pageable = PageRequest.of(zeroIndexedPage, limit, Sort.by(Sort.Direction.DESC, "rating"));
        return recipeRepository.findAll(pageable);
    }

    public List<Recipe> searchRecipes(String calories, String title, String cuisine,
                                      String totalTime, String rating) {
        List<Recipe> all = recipeRepository.findAll();

        return all.stream()
                .filter(r -> title == null || (r.getTitle() != null &&
                        r.getTitle().toLowerCase().contains(title.toLowerCase())))
                .filter(r -> cuisine == null || (r.getCuisine() != null &&
                        r.getCuisine().toLowerCase().contains(cuisine.toLowerCase())))
                .filter(r -> rating == null ||
                        matchesCondition(r.getRating() == null ? null : r.getRating().doubleValue(), rating))
                .filter(r -> totalTime == null ||
                        matchesCondition(r.getTotalTime() == null ? null : r.getTotalTime().doubleValue(), totalTime))
                .filter(r -> calories == null || matchesCondition(extractCalories(r), calories))
                .collect(java.util.stream.Collectors.toList());
    }



    private boolean matchesCondition(Double actual, String condition) {
        if (actual == null) return false;
        String op;
        String numPart;
        if (condition.startsWith("<=") || condition.startsWith(">=")) {
            op = condition.substring(0, 2);
            numPart = condition.substring(2);
        } else if (condition.startsWith("<") || condition.startsWith(">") || condition.startsWith("=")) {
            op = condition.substring(0, 1);
            numPart = condition.substring(1);
        } else {
            op = "=";
            numPart = condition;
        }
        double value;
        try {
            value = Double.parseDouble(numPart);
        } catch (NumberFormatException e) {
            return false;
        }
        return switch (op) {
            case "<=" -> actual <= value;
            case ">=" -> actual >= value;
            case "<" -> actual < value;
            case ">" -> actual > value;
            default -> actual.equals(value);
        };
    }

    // nutrients.calories is stored as "389 kcal" — strip non-numeric chars to compare
    private Double extractCalories(Recipe r) {
        if (r.getNutrients() == null) return null;
        Object cal = r.getNutrients().get("calories");
        if (cal == null) return null;
        String digits = cal.toString().replaceAll("[^0-9.]", "");
        if (digits.isEmpty()) return null;
        try {
            return Double.parseDouble(digits);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}