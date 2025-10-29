package com.example.doigtdor.controller;

import com.example.doigtdor.entity.Rating;
import com.example.doigtdor.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/ratings")
@CrossOrigin(origins = "http://localhost:4200")
public class RatingController {

    @Autowired
    private RatingService ratingService;

    @GetMapping("/recipe/{recipeId}")
    public List<Rating> getRatingsByRecipe(@PathVariable Long recipeId) {
        return ratingService.getRatingsByRecipe(recipeId);
    }

    @GetMapping("/user/{userId}")
    public List<Rating> getRatingsByUser(@PathVariable Long userId) {
        return ratingService.getRatingsByUser(userId);
    }

    @GetMapping("/user/{userId}/recipe/{recipeId}")
    public ResponseEntity<?> getUserRatingForRecipe(@PathVariable Long userId, @PathVariable Long recipeId) {
        Optional<Rating> rating = ratingService.getUserRatingForRecipe(userId, recipeId);
        if (rating.isPresent()) {
            return ResponseEntity.ok(rating.get());
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("exists", false);
            response.put("message", "Aucune évaluation trouvée");
            return ResponseEntity.ok(response);
        }
    }
    @PostMapping
    public ResponseEntity<?> createRating(@RequestBody Map<String, Object> ratingRequest) {
        try {
            Long userId = Long.valueOf(ratingRequest.get("userId").toString());
            Long recipeId = Long.valueOf(ratingRequest.get("recipeId").toString());
            Integer stars = Integer.valueOf(ratingRequest.get("stars").toString());
            String comment = (String) ratingRequest.get("comment");

            Rating rating = ratingService.createRating(userId, recipeId, stars, comment);
            return ResponseEntity.ok(rating);
        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRating(@PathVariable Long id, @RequestBody Map<String, Object> ratingRequest) {
        try {
            Integer stars = Integer.valueOf(ratingRequest.get("stars").toString());
            String comment = (String) ratingRequest.get("comment");

            Rating rating = ratingService.updateRating(id, stars, comment);
            return ResponseEntity.ok(rating);
        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRating(@PathVariable Long id) {
        try {
            ratingService.deleteRating(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Évaluation supprimée avec succès");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", "Erreur lors de la suppression");
            return ResponseEntity.badRequest().body(response);
        }
    }
}