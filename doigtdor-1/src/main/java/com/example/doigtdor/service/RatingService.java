package com.example.doigtdor.service;

import com.example.doigtdor.entity.Rating;
import com.example.doigtdor.entity.Recipe;
import com.example.doigtdor.entity.User;
import com.example.doigtdor.repositorie.RatingRepository;
import com.example.doigtdor.repositorie.RecipeRepository;
import com.example.doigtdor.repositorie.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class RatingService {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    public List<Rating> getRatingsByRecipe(Long recipeId) {
        return ratingRepository.findByRecipeId(recipeId);
    }

    public List<Rating> getRatingsByUser(Long userId) {
        return ratingRepository.findByUserId(userId);
    }

    public Rating createRating(Long userId, Long recipeId, Integer stars, String comment) {
        // Vérifier si l'utilisateur a déjà noté cette recette
        if (ratingRepository.existsByUserIdAndRecipeId(userId, recipeId)) {
            throw new RuntimeException("Vous avez déjà noté cette recette");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new RuntimeException("Recette non trouvée"));

        Rating rating = new Rating(stars, comment, user, recipe);
        return ratingRepository.save(rating);
    }

    public Rating updateRating(Long ratingId, Integer stars, String comment) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée"));
        
        rating.setStars(stars);
        rating.setComment(comment);
        return ratingRepository.save(rating);
    }

    public void deleteRating(Long ratingId) {
        ratingRepository.deleteById(ratingId);
    }

    public Optional<Rating> getUserRatingForRecipe(Long userId, Long recipeId) {
        return ratingRepository.findByUserIdAndRecipeId(userId, recipeId);
    }
}