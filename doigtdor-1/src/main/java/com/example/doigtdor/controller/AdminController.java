package com.example.doigtdor.controller;

import com.example.doigtdor.entity.*;
import com.example.doigtdor.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private ChefService chefService;
    
    @Autowired
    private RecipeService recipeService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private ReservationService reservationService;
    
    @Autowired
    private UserService userService;
    @Autowired
    private MenuService menuService;
    
    // Authentification admin
    @PostMapping("/login")
    public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> credentials) {
        try {
            String email = credentials.get("email");
            String password = credentials.get("password");
            
            User admin = adminService.login(email, password);
            admin.setPassword(null); // Ne pas renvoyer le mot de passe
            
            Map<String, Object> response = new HashMap<>();
            response.put("admin", admin);
            response.put("message", "Login successful");
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // Gestion des chefs
    @GetMapping("/chefs")
    public List<Chef> getAllChefs() {
        return chefService.getAllChefs();
    }
    
    @PostMapping("/chefs")
    public ResponseEntity<?> createChef(@RequestBody Chef chef) {
        try {
            Chef savedChef = chefService.saveChef(chef);
            return ResponseEntity.ok(savedChef);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/chefs/{id}")
    public ResponseEntity<?> updateChef(@PathVariable Long id, @RequestBody Chef chefDetails) {
        try {
            Chef chef = chefService.getChefById(id)
                .orElseThrow(() -> new RuntimeException("Chef not found"));
            
            chef.setName(chefDetails.getName());
            chef.setImage(chefDetails.getImage());
            chef.setDescription(chefDetails.getDescription());
            chef.setMoreInfo(chefDetails.getMoreInfo());
            
            Chef updatedChef = chefService.saveChef(chef);
            return ResponseEntity.ok(updatedChef);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/chefs/{id}")
    public ResponseEntity<?> deleteChef(@PathVariable Long id) {
        try {
            chefService.deleteChef(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Chef deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Gestion des plats
    @GetMapping("/recipes")
    public List<Recipe> getAllRecipes() {
        return recipeService.getAllRecipes();
    }
    
    @PostMapping("/recipes")
    public ResponseEntity<?> createRecipe(@RequestBody Recipe recipe) {
        try {
            Recipe savedRecipe = recipeService.saveRecipe(recipe);
            return ResponseEntity.ok(savedRecipe);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/recipes/{id}")
    public ResponseEntity<?> updateRecipe(@PathVariable Long id, @RequestBody Recipe recipeDetails) {
        try {
            Recipe recipe = recipeService.getRecipeById(id)
                .orElseThrow(() -> new RuntimeException("Recipe not found"));
            
            recipe.setTitle(recipeDetails.getTitle());
            recipe.setDescription(recipeDetails.getDescription());
            recipe.setImageUrl(recipeDetails.getImageUrl());
            recipe.setCategory(recipeDetails.getCategory());
            recipe.setIngredients(recipeDetails.getIngredients());
            recipe.setPrice(recipeDetails.getPrice());
            
            Recipe updatedRecipe = recipeService.saveRecipe(recipe);
            return ResponseEntity.ok(updatedRecipe);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/recipes/{id}")
    public ResponseEntity<?> deleteRecipe(@PathVariable Long id) {
        try {
            recipeService.deleteRecipe(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Recipe deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Gestion des commandes
    @GetMapping("/orders")
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }
    
    @PutMapping("/orders/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> status) {
        try {
            String newStatus = status.get("status");
            Order updatedOrder = orderService.updateOrderStatus(id, newStatus);
            return ResponseEntity.ok(updatedOrder);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Gestion des réservations
    @GetMapping("/reservations")
    public List<Reservation> getAllReservations() {
        return reservationService.getAllReservations();
    }
    
    @PutMapping("/reservations/{id}/status")
    public ResponseEntity<?> updateReservationStatus(@PathVariable Long id, @RequestBody Map<String, String> status) {
        try {
            String newStatus = status.get("status");
            Reservation reservation = reservationService.getReservationById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));
            
            reservation.setStatus(newStatus);
            Reservation updatedReservation = reservationService.saveReservation(reservation);
            return ResponseEntity.ok(updatedReservation);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Statistiques
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalUsers", userService.getAllUsers().size());
        stats.put("totalOrders", orderService.getAllOrders().size());
        stats.put("totalReservations", reservationService.getAllReservations().size());
        stats.put("totalRecipes", recipeService.getAllRecipes().size());
        stats.put("totalChefs", chefService.getAllChefs().size());
        stats.put("totalMenu", menuService.getAllMenus().size());
        
        return ResponseEntity.ok(stats);
    }
}