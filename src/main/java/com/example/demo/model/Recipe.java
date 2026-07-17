package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.example.demo.service.NaNSafeDeserializers;
import jakarta.persistence.*;

import java.util.Map;

@Entity
@Table(name = "recipes")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cuisine;
    private String title;

    @JsonDeserialize(using = NaNSafeDeserializers.SafeFloatDeserializer.class)
    private Float rating;

    @JsonDeserialize(using = NaNSafeDeserializers.SafeIntegerDeserializer.class)
    @Column(name = "prep_time")
    private Integer prepTime;

    @JsonDeserialize(using = NaNSafeDeserializers.SafeIntegerDeserializer.class)
    @Column(name = "cook_time")
    private Integer cookTime;

    @JsonDeserialize(using = NaNSafeDeserializers.SafeIntegerDeserializer.class)
    @Column(name = "total_time")
    private Integer totalTime;

    @Column(length = 2000)
    private String description;

    @Convert(converter = JsonMapConverter.class)
    @Column(length = 4000)
    private Map<String, Object> nutrients;

    private String serves;

    public Recipe() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Float getRating() { return rating; }
    public void setRating(Float rating) { this.rating = rating; }
    public Integer getPrepTime() { return prepTime; }
    public void setPrepTime(Integer prepTime) { this.prepTime = prepTime; }
    public Integer getCookTime() { return cookTime; }
    public void setCookTime(Integer cookTime) { this.cookTime = cookTime; }
    public Integer getTotalTime() { return totalTime; }
    public void setTotalTime(Integer totalTime) { this.totalTime = totalTime; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Map<String, Object> getNutrients() { return nutrients; }
    public void setNutrients(Map<String, Object> nutrients) { this.nutrients = nutrients; }
    public String getServes() { return serves; }
    public void setServes(String serves) { this.serves = serves; }
}

