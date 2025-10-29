package com.example.doigtdor.repositorie;

import com.example.doigtdor.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    List<Recipe> findByCategory(String category);
    List<Recipe> findByCategoryIn(List<String> categories);
}