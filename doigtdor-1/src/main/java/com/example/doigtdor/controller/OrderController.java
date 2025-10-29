package com.example.doigtdor.controller;

import com.example.doigtdor.dto.OrderRequest;
import com.example.doigtdor.entity.Order;
import com.example.doigtdor.entity.OrderItem;
import com.example.doigtdor.entity.Recipe;
import com.example.doigtdor.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:4200")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @GetMapping
    public List<Order> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        System.out.println("Nombre de commandes récupérées : " + orders.size());
        return orders;
    }
    
    @GetMapping("/user/{userId}")
    public List<Order> getOrdersByUser(@PathVariable("userId") Long userId) {
        return orderService.getOrdersByUser(userId);
    }
    
    @GetMapping("/status/{status}")
    public List<Order> getOrdersByStatus(@PathVariable String status) {
        return orderService.getOrdersByStatus(status);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable("id") Long id) {
        Optional<Order> order = orderService.getOrderById(id);
        return order.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/user/{userId}")
    public ResponseEntity<?> createOrder(@PathVariable("userId") Long userId, @RequestBody OrderRequest orderRequest) {
        try {
            // Validation des données
            if (orderRequest == null) {
                return ResponseEntity.badRequest().body(createErrorResponse("Order request cannot be null"));
            }
            
            if (orderRequest.getItems() == null || orderRequest.getItems().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("Order must contain at least one item"));
            }
            
            // Convertir OrderRequest en Order entity
            Order order = new Order();
            order.setAddress(orderRequest.getAddress());
            order.setSpecialInstructions(orderRequest.getSpecialInstructions());
            
            // Convertir OrderItemRequest en OrderItem entities
            List<OrderItem> orderItems = new ArrayList<>();
            for (com.example.doigtdor.dto.OrderItemRequest itemRequest : orderRequest.getItems()) {
                OrderItem orderItem = new OrderItem();
                
                // Créer une recette avec seulement l'ID (le service récupérera le prix)
                Recipe recipe = new Recipe();
                recipe.setId(itemRequest.getRecipeId());
                
                orderItem.setRecipe(recipe);
                orderItem.setQuantity(itemRequest.getQuantity());
                // Le prix sera défini dans le service
                
                orderItems.add(orderItem);
            }
            
            Order createdOrder = orderService.createOrder(userId, order, orderItems);
            return ResponseEntity.ok(createdOrder);
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(createErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable("id") Long id, @RequestBody Map<String, String> status) {
        try {
            if (status == null || status.get("status") == null) {
                return ResponseEntity.badRequest().build();
            }
            Order order = orderService.updateOrderStatus(id, status.get("status"));
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable("id") Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.ok().build();
    }
    
    // Méthode utilitaire pour créer des réponses d'erreur sécurisées
    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> response = new HashMap<>();
        response.put("error", message != null ? message : "Unknown error");
        return response;
    }
}