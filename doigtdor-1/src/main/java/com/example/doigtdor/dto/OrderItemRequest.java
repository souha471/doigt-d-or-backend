package com.example.doigtdor.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OrderItemRequest {
    private Long recipeId;
    private Integer quantity;
    
    // Getters et Setters
    public Long getRecipeId() {
        return recipeId;
    }
    
    public void setRecipeId(Long recipeId) {
        this.recipeId = recipeId;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}